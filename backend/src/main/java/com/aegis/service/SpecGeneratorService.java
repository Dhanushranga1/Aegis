package com.aegis.service;

import com.aegis.exception.ResourceNotFoundException;
import com.aegis.model.PendingSpec;
import com.aegis.model.ShadowApi;
import com.aegis.model.ShadowApiSample;
import com.aegis.repository.PendingSpecRepository;
import com.aegis.repository.ShadowApiRepository;
import com.aegis.repository.ShadowApiSampleRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Service that generates OpenAPI 3.0 spec fragments for shadow API endpoints.
 *
 * <p>Uses request/response samples captured by {@link SampleCaptureService} to infer
 * JSON schemas using a custom Jackson-based schema inferrer. The generated YAML fragment
 * is stored as a {@link PendingSpec} awaiting user review and approval.</p>
 *
 * <p>Schema inference is performed without any external library. An optional AI-generated
 * one-sentence description can be added if {@link LLMService} is enabled.</p>
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Service
@Slf4j
public class SpecGeneratorService {

    private static final int MAX_SAMPLES_FOR_INFERENCE = 5;

    @Autowired
    private ShadowApiRepository shadowApiRepository;

    @Autowired
    private ShadowApiSampleRepository sampleRepository;

    @Autowired
    private PendingSpecRepository pendingSpecRepository;

    @Autowired
    private LLMService llmService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Generates an OpenAPI 3.0 YAML fragment for the given shadow API and stores it
     * as a {@link PendingSpec} awaiting user review.
     *
     * @param shadowApiId the ID of the shadow API to document
     * @return the created {@link PendingSpec} entity
     * @throws ResourceNotFoundException if no shadow API with the given ID exists
     * @throws IllegalStateException     if no samples have been captured for this shadow API
     */
    @Transactional
    public PendingSpec generateSpec(Long shadowApiId) {
        ShadowApi shadowApi = shadowApiRepository.findById(shadowApiId)
                .orElseThrow(() -> new ResourceNotFoundException("Shadow API not found: id=" + shadowApiId));

        List<ShadowApiSample> samples = sampleRepository
                .findByShadowApiIdLimit(shadowApiId, MAX_SAMPLES_FOR_INFERENCE);

        if (samples.isEmpty()) {
            throw new IllegalStateException(
                    "No samples captured yet for shadow API id=" + shadowApiId +
                    ". Make additional requests to this endpoint first.");
        }

        log.info("Generating OpenAPI spec for shadow API id={} ({} samples)", shadowApiId, samples.size());

        String requestSchema = inferRequestSchema(samples);
        String responseSchema = inferResponseSchema(samples);
        String mostCommonStatus = getMostCommonStatus(samples);

        String generatedSpec = buildOpenApiFragment(
                shadowApi.getMethod(), shadowApi.getPath(),
                requestSchema, responseSchema, mostCommonStatus);

        String aiDescription = llmService.isEnabled()
                ? llmService.generateDescription(shadowApi.getMethod(), shadowApi.getPath(),
                        requestSchema, responseSchema)
                : null;

        PendingSpec pendingSpec = new PendingSpec();
        pendingSpec.setShadowApi(shadowApi);
        pendingSpec.setGeneratedSpec(generatedSpec);
        pendingSpec.setAiDescription(aiDescription);

        PendingSpec saved = pendingSpecRepository.save(pendingSpec);
        log.info("Pending spec created: id={} for shadow API id={}", saved.getId(), shadowApiId);

        return saved;
    }

    /**
     * Approves a pending spec and marks the shadow API as resolved.
     *
     * @param pendingSpecId the ID of the pending spec to approve
     * @return the updated {@link PendingSpec} entity
     * @throws ResourceNotFoundException if no pending spec with the given ID exists
     */
    @Transactional
    public PendingSpec approveSpec(Long pendingSpecId) {
        PendingSpec pendingSpec = pendingSpecRepository.findById(pendingSpecId)
                .orElseThrow(() -> new ResourceNotFoundException("Pending spec not found: id=" + pendingSpecId));

        pendingSpec.setApproved(true);
        PendingSpec saved = pendingSpecRepository.save(pendingSpec);

        ShadowApi shadowApi = pendingSpec.getShadowApi();
        shadowApi.setResolved(true);
        shadowApiRepository.save(shadowApi);

        log.info("Pending spec id={} approved; shadow API id={} marked resolved",
                pendingSpecId, shadowApi.getId());

        return saved;
    }

    // -------------------------------------------------------------------------
    // Schema inference (custom Jackson-based, no external library required)
    // -------------------------------------------------------------------------

    /**
     * Infers a merged JSON schema from the request bodies of the given samples.
     *
     * @param samples the captured traffic samples
     * @return a YAML-formatted schema string, or {@code null} if no parseable bodies exist
     */
    private String inferRequestSchema(List<ShadowApiSample> samples) {
        List<JsonNode> bodies = new ArrayList<>();
        for (ShadowApiSample sample : samples) {
            if (sample.getRequestBody() != null && !sample.getRequestBody().isBlank()) {
                try {
                    bodies.add(objectMapper.readTree(sample.getRequestBody()));
                } catch (Exception e) {
                    log.debug("Could not parse request body for sample id={}", sample.getId());
                }
            }
        }
        if (bodies.isEmpty()) {
            return null;
        }
        ObjectNode schema = mergeSchemas(bodies);
        return nodeToInlineYaml(schema, 12);
    }

    /**
     * Infers a merged JSON schema from the response bodies of the given samples.
     *
     * @param samples the captured traffic samples
     * @return a YAML-formatted schema string, or {@code null} if no parseable bodies exist
     */
    private String inferResponseSchema(List<ShadowApiSample> samples) {
        List<JsonNode> bodies = new ArrayList<>();
        for (ShadowApiSample sample : samples) {
            if (sample.getResponseBody() != null && !sample.getResponseBody().isBlank()) {
                try {
                    bodies.add(objectMapper.readTree(sample.getResponseBody()));
                } catch (Exception e) {
                    log.debug("Could not parse response body for sample id={}", sample.getId());
                }
            }
        }
        if (bodies.isEmpty()) {
            return null;
        }
        ObjectNode schema = mergeSchemas(bodies);
        return nodeToInlineYaml(schema, 14);
    }

    /**
     * Infers the JSON schema of a single {@link JsonNode} value.
     *
     * @param node the JSON value to inspect
     * @return an {@link ObjectNode} representing the OpenAPI-compatible schema
     */
    private ObjectNode inferSchema(JsonNode node) {
        ObjectNode schema = objectMapper.createObjectNode();

        if (node == null || node.isNull()) {
            schema.put("type", "string");
            schema.put("nullable", true);
        } else if (node.isObject()) {
            schema.put("type", "object");
            ObjectNode properties = objectMapper.createObjectNode();
            Iterator<Map.Entry<String, JsonNode>> fields = node.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> field = fields.next();
                properties.set(field.getKey(), inferSchema(field.getValue()));
            }
            schema.set("properties", properties);
        } else if (node.isArray()) {
            schema.put("type", "array");
            ArrayNode arr = (ArrayNode) node;
            if (arr.size() > 0) {
                schema.set("items", inferSchema(arr.get(0)));
            } else {
                ObjectNode items = objectMapper.createObjectNode();
                items.put("type", "object");
                schema.set("items", items);
            }
        } else if (node.isBoolean()) {
            schema.put("type", "boolean");
        } else if (node.isIntegralNumber()) {
            schema.put("type", "integer");
        } else if (node.isFloatingPointNumber()) {
            schema.put("type", "number");
        } else {
            schema.put("type", "string");
        }

        return schema;
    }

    /**
     * Merges schemas inferred from multiple JSON samples into a single unified schema.
     * Object property sets are unioned; type conflicts resolve to "string".
     *
     * @param samples a non-empty list of JSON sample values
     * @return the merged {@link ObjectNode} schema
     */
    private ObjectNode mergeSchemas(List<JsonNode> samples) {
        ObjectNode merged = inferSchema(samples.get(0));
        for (int i = 1; i < samples.size(); i++) {
            ObjectNode next = inferSchema(samples.get(i));
            mergeInto(merged, next);
        }
        return merged;
    }

    /**
     * Merges {@code next} schema into {@code base} in place, unioning properties.
     *
     * @param base the schema to merge into
     * @param next the schema to merge from
     */
    private void mergeInto(ObjectNode base, ObjectNode next) {
        // If types differ, fall back to string
        String baseType = base.path("type").asText("string");
        String nextType = next.path("type").asText("string");
        if (!baseType.equals(nextType)) {
            base.put("type", "string");
            base.remove("properties");
            base.remove("items");
            return;
        }

        if ("object".equals(baseType) && next.has("properties")) {
            ObjectNode baseProps = (ObjectNode) base.get("properties");
            if (baseProps == null) {
                baseProps = objectMapper.createObjectNode();
                base.set("properties", baseProps);
            }
            ObjectNode nextProps = (ObjectNode) next.get("properties");
            Iterator<Map.Entry<String, JsonNode>> fields = nextProps.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> field = fields.next();
                if (baseProps.has(field.getKey())) {
                    mergeInto((ObjectNode) baseProps.get(field.getKey()), (ObjectNode) field.getValue());
                } else {
                    baseProps.set(field.getKey(), field.getValue());
                }
            }
        }
    }

    /**
     * Converts an {@link ObjectNode} schema into an indented inline YAML string
     * suitable for embedding in an OpenAPI document.
     *
     * @param schema the schema to serialize
     * @param indent the base indentation level (number of spaces)
     * @return an indented YAML string
     */
    private String nodeToInlineYaml(ObjectNode schema, int indent) {
        StringBuilder sb = new StringBuilder();
        String pad = " ".repeat(indent);
        String type = schema.path("type").asText("object");

        sb.append("\n").append(pad).append("type: ").append(type);

        if (schema.has("nullable") && schema.get("nullable").asBoolean()) {
            sb.append("\n").append(pad).append("nullable: true");
        }

        if ("object".equals(type) && schema.has("properties")) {
            sb.append("\n").append(pad).append("properties:");
            Iterator<Map.Entry<String, JsonNode>> props = schema.get("properties").fields();
            while (props.hasNext()) {
                Map.Entry<String, JsonNode> prop = props.next();
                sb.append("\n").append(pad).append("  ").append(prop.getKey()).append(":");
                sb.append(nodeToInlineYaml((ObjectNode) prop.getValue(), indent + 4));
            }
        } else if ("array".equals(type) && schema.has("items")) {
            sb.append("\n").append(pad).append("items:");
            sb.append(nodeToInlineYaml((ObjectNode) schema.get("items"), indent + 2));
        }

        return sb.toString();
    }

    // -------------------------------------------------------------------------
    // OpenAPI fragment builder
    // -------------------------------------------------------------------------

    /**
     * Assembles an OpenAPI 3.0 YAML path fragment from inferred schemas.
     *
     * @param method         the HTTP method (e.g. "GET")
     * @param path           the normalized path (e.g. "/users/{id}")
     * @param requestSchema  inline YAML schema for the request body, or {@code null}
     * @param responseSchema inline YAML schema for the response body, or {@code null}
     * @param statusCode     the most common HTTP status code seen in samples
     * @return a YAML string representing the OpenAPI path item
     */
    private String buildOpenApiFragment(String method, String path,
            String requestSchema, String responseSchema, String statusCode) {

        StringBuilder yaml = new StringBuilder();
        yaml.append(path).append(":\n");
        yaml.append("  ").append(method.toLowerCase()).append(":\n");
        yaml.append("    summary: \"Auto-generated: ").append(method).append(" ").append(path).append("\"\n");
        yaml.append("    description: \"Automatically generated from captured traffic samples\"\n");
        yaml.append("    tags:\n");
        yaml.append("      - auto-generated\n");

        if (requestSchema != null) {
            yaml.append("    requestBody:\n");
            yaml.append("      content:\n");
            yaml.append("        application/json:\n");
            yaml.append("          schema:").append(requestSchema).append("\n");
        }

        yaml.append("    responses:\n");
        yaml.append("      '").append(statusCode).append("':\n");
        yaml.append("        description: \"Successful response\"\n");

        if (responseSchema != null) {
            yaml.append("        content:\n");
            yaml.append("          application/json:\n");
            yaml.append("            schema:").append(responseSchema).append("\n");
        }

        return yaml.toString();
    }

    private String getMostCommonStatus(List<ShadowApiSample> samples) {
        return samples.stream()
                .filter(s -> s.getResponseStatus() != null)
                .collect(java.util.stream.Collectors.groupingBy(
                        ShadowApiSample::getResponseStatus,
                        java.util.stream.Collectors.counting()))
                .entrySet().stream()
                .max(java.util.Map.Entry.comparingByValue())
                .map(e -> e.getKey().toString())
                .orElse("200");
    }
}
