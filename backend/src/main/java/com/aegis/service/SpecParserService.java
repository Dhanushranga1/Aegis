package com.aegis.service;

import com.aegis.dto.SpecUploadResponse;
import com.aegis.exception.SpecParsingException;
import com.aegis.model.ApiSpec;
import com.aegis.model.Endpoint;
import com.aegis.repository.ApiSpecRepository;
import com.aegis.repository.EndpointRepository;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.parser.OpenAPIV3Parser;
import io.swagger.v3.parser.core.models.ParseOptions;
import io.swagger.v3.parser.core.models.SwaggerParseResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Service responsible for parsing uploaded OpenAPI 3.0 specifications and storing
 * all discovered endpoints in the database.
 *
 * <p>Uses the swagger-parser library ({@code io.swagger.v3:swagger-parser}) to handle
 * both YAML and JSON formats. Each path+method combination in the spec is stored as an
 * {@link Endpoint} record that the reconciliation engine uses for traffic matching.</p>
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Service
@Slf4j
public class SpecParserService {

    @Autowired
    private ApiSpecRepository apiSpecRepository;

    @Autowired
    private EndpointRepository endpointRepository;

    /**
     * Parses an uploaded OpenAPI specification file and persists all discovered endpoints.
     *
     * @param name    human-readable name for the specification
     * @param version version label for the specification
     * @param file    the uploaded YAML or JSON OpenAPI 3.0 file
     * @return a response DTO summarizing the upload result
     * @throws SpecParsingException if the file cannot be read or parsed as a valid OpenAPI spec
     */
    @Transactional
    public SpecUploadResponse parseAndStore(String name, String version, MultipartFile file) {
        log.info("Parsing spec '{}' version '{}' (file: {}, size: {} bytes)",
                name, version, file.getOriginalFilename(), file.getSize());

        String content = readFileContent(file);
        OpenAPI openApi = parseOpenApiContent(content);

        ApiSpec spec = new ApiSpec();
        spec.setName(name);
        spec.setVersion(version);
        spec.setContent(content);
        ApiSpec savedSpec = apiSpecRepository.save(spec);

        List<Endpoint> endpoints = extractEndpoints(openApi, savedSpec);
        endpointRepository.saveAll(endpoints);

        long deprecatedCount = endpoints.stream().filter(Endpoint::isDeprecated).count();

        log.info("Spec '{}' parsed successfully: {} endpoints ({} deprecated)",
                name, endpoints.size(), deprecatedCount);

        return new SpecUploadResponse(
                savedSpec.getId(), savedSpec.getName(), savedSpec.getVersion(),
                endpoints.size(), (int) deprecatedCount, savedSpec.getUploadedAt());
    }

    /**
     * Extracts all HTTP endpoints from a parsed OpenAPI object.
     *
     * <p>For each path in the spec, all HTTP methods (GET, POST, PUT, DELETE, PATCH,
     * OPTIONS, HEAD) are extracted. The {@code deprecated} flag from the operation
     * is preserved.</p>
     *
     * @param openApi the parsed OpenAPI model
     * @param spec    the owning {@link ApiSpec} entity
     * @return list of {@link Endpoint} entities ready to be persisted
     */
    List<Endpoint> extractEndpoints(OpenAPI openApi, ApiSpec spec) {
        List<Endpoint> endpoints = new ArrayList<>();

        if (openApi.getPaths() == null) {
            log.warn("Spec '{}' has no paths defined", spec.getName());
            return endpoints;
        }

        for (Map.Entry<String, PathItem> pathEntry : openApi.getPaths().entrySet()) {
            String path = pathEntry.getKey();
            PathItem pathItem = pathEntry.getValue();

            addEndpointIfPresent(endpoints, spec, "GET",     path, pathItem.getGet());
            addEndpointIfPresent(endpoints, spec, "POST",    path, pathItem.getPost());
            addEndpointIfPresent(endpoints, spec, "PUT",     path, pathItem.getPut());
            addEndpointIfPresent(endpoints, spec, "DELETE",  path, pathItem.getDelete());
            addEndpointIfPresent(endpoints, spec, "PATCH",   path, pathItem.getPatch());
            addEndpointIfPresent(endpoints, spec, "OPTIONS", path, pathItem.getOptions());
            addEndpointIfPresent(endpoints, spec, "HEAD",    path, pathItem.getHead());
        }

        return endpoints;
    }

    private void addEndpointIfPresent(List<Endpoint> endpoints, ApiSpec spec,
            String method, String path, io.swagger.v3.oas.models.Operation operation) {
        if (operation == null) {
            return;
        }
        Endpoint endpoint = new Endpoint();
        endpoint.setSpec(spec);
        endpoint.setMethod(method);
        endpoint.setPath(path);
        endpoint.setDeprecated(Boolean.TRUE.equals(operation.getDeprecated()));
        endpoints.add(endpoint);
    }

    private String readFileContent(MultipartFile file) {
        try {
            return new String(file.getBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new SpecParsingException("Failed to read uploaded specification file: " + e.getMessage(), e);
        }
    }

    private OpenAPI parseOpenApiContent(String content) {
        ParseOptions options = new ParseOptions();
        options.setResolve(true);

        SwaggerParseResult result = new OpenAPIV3Parser().readContents(content, null, options);

        if (result.getOpenAPI() == null) {
            String messages = result.getMessages() != null
                    ? String.join("; ", result.getMessages())
                    : "Unknown parse error";
            throw new SpecParsingException("Invalid OpenAPI specification: " + messages);
        }

        return result.getOpenAPI();
    }
}
