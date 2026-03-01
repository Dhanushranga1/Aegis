package com.aegis.service;

import com.aegis.model.ApiSpec;
import com.aegis.model.Endpoint;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Paths;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.aegis.repository.ApiSpecRepository;
import com.aegis.repository.EndpointRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link SpecParserService}.
 *
 * <p>Verifies that endpoints are correctly extracted from parsed OpenAPI objects,
 * including proper handling of the deprecated flag.</p>
 */
@ExtendWith(MockitoExtension.class)
class SpecParserServiceTest {

    @InjectMocks
    private SpecParserService service;

    @Mock
    private ApiSpecRepository apiSpecRepository;

    @Mock
    private EndpointRepository endpointRepository;

    @Test
    void extractEndpoints_singleGetEndpoint_shouldExtractCorrectly() {
        OpenAPI openAPI = buildOpenApi("/users", "GET", false);
        ApiSpec spec = new ApiSpec();
        spec.setName("Test API");

        List<Endpoint> endpoints = service.extractEndpoints(openAPI, spec);

        assertThat(endpoints).hasSize(1);
        assertThat(endpoints.get(0).getMethod()).isEqualTo("GET");
        assertThat(endpoints.get(0).getPath()).isEqualTo("/users");
        assertThat(endpoints.get(0).isDeprecated()).isFalse();
    }

    @Test
    void extractEndpoints_deprecatedEndpoint_shouldSetDeprecatedFlag() {
        OpenAPI openAPI = buildOpenApi("/api/v1/users", "GET", true);
        ApiSpec spec = new ApiSpec();

        List<Endpoint> endpoints = service.extractEndpoints(openAPI, spec);

        assertThat(endpoints).hasSize(1);
        assertThat(endpoints.get(0).isDeprecated()).isTrue();
    }

    @Test
    void extractEndpoints_multipleMethodsSamePath_shouldExtractAll() {
        OpenAPI openAPI = new OpenAPI();
        Paths paths = new Paths();
        PathItem pathItem = new PathItem();
        pathItem.setGet(new Operation());
        pathItem.setPost(new Operation());
        pathItem.setPut(new Operation());
        paths.addPathItem("/resources", pathItem);
        openAPI.setPaths(paths);

        ApiSpec spec = new ApiSpec();
        List<Endpoint> endpoints = service.extractEndpoints(openAPI, spec);

        assertThat(endpoints).hasSize(3);
        assertThat(endpoints.stream().map(Endpoint::getMethod))
                .containsExactlyInAnyOrder("GET", "POST", "PUT");
    }

    @Test
    void extractEndpoints_nullPaths_shouldReturnEmptyList() {
        OpenAPI openAPI = new OpenAPI();
        openAPI.setPaths(null);
        ApiSpec spec = new ApiSpec();

        List<Endpoint> endpoints = service.extractEndpoints(openAPI, spec);

        assertThat(endpoints).isEmpty();
    }

    private OpenAPI buildOpenApi(String path, String method, boolean deprecated) {
        OpenAPI openAPI = new OpenAPI();
        Paths paths = new Paths();
        PathItem pathItem = new PathItem();
        Operation operation = new Operation();
        operation.setDeprecated(deprecated);

        switch (method.toUpperCase()) {
            case "GET" -> pathItem.setGet(operation);
            case "POST" -> pathItem.setPost(operation);
            case "PUT" -> pathItem.setPut(operation);
            case "DELETE" -> pathItem.setDelete(operation);
        }

        paths.addPathItem(path, pathItem);
        openAPI.setPaths(paths);
        return openAPI;
    }
}
