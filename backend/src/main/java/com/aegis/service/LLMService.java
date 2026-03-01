package com.aegis.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/**
 * Optional service for generating AI-powered descriptions for shadow API endpoints.
 *
 * <p>AI integration is disabled by default ({@code aegis.ai.enabled=false}) and requires
 * explicit configuration. When disabled, this service returns {@code null} for all
 * description requests, causing the auto-documentation feature to omit descriptions.</p>
 *
 * <p>Supported providers:
 * <ul>
 *   <li>{@code claude} — Anthropic Claude API</li>
 *   <li>{@code openai} — OpenAI API</li>
 *   <li>{@code ollama} — Local Ollama instance</li>
 *   <li>{@code none} — Disabled (default)</li>
 * </ul>
 * </p>
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Service
@Slf4j
public class LLMService {

    @Value("${aegis.ai.enabled:false}")
    private boolean aiEnabled;

    @Value("${aegis.ai.provider:none}")
    private String provider;

    @Value("${aegis.ai.api-key:}")
    private String apiKey;

    @Value("${aegis.ai.ollama-endpoint:http://localhost:11434}")
    private String ollamaEndpoint;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Returns whether AI description generation is enabled.
     *
     * @return true if the AI integration is configured and enabled
     */
    public boolean isEnabled() {
        return aiEnabled && !"none".equals(provider);
    }

    /**
     * Generates a one-sentence description for a shadow API endpoint based on its spec fragment.
     *
     * <p>Uses a minimal prompt (fewer than 100 tokens) to keep costs negligible.
     * Returns {@code null} if AI is disabled or if the API call fails.</p>
     *
     * @param method         the HTTP method of the shadow API
     * @param path           the normalized path of the shadow API
     * @param requestSchema  inferred JSON schema for the request body (may be null)
     * @param responseSchema inferred JSON schema for the response body (may be null)
     * @return a one-sentence description, or null if AI is disabled or unavailable
     */
    public String generateDescription(String method, String path,
            String requestSchema, String responseSchema) {
        if (!isEnabled()) {
            return null;
        }

        String prompt = buildPrompt(method, path, requestSchema, responseSchema);

        try {
            return switch (provider.toLowerCase()) {
                case "claude" -> callClaude(prompt);
                case "openai" -> callOpenAI(prompt);
                case "ollama" -> callOllama(prompt);
                default -> null;
            };
        } catch (Exception e) {
            log.warn("AI description generation failed for {} {}: {}", method, path, e.getMessage());
            return null;
        }
    }

    private String buildPrompt(String method, String path, String requestSchema, String responseSchema) {
        return String.format(
                "Write exactly 1 sentence describing this API endpoint: %s %s. " +
                "Request schema: %s. Response schema: %s. " +
                "Be concise and technical. Do not include the method or path in your answer.",
                method, path,
                requestSchema != null ? requestSchema : "none",
                responseSchema != null ? responseSchema : "unknown");
    }

    @SuppressWarnings("unchecked")
    private String callClaude(String prompt) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-api-key", apiKey);
        headers.set("anthropic-version", "2023-06-01");

        Map<String, Object> body = Map.of(
                "model", "claude-haiku-4-5-20251001",
                "max_tokens", 100,
                "messages", List.of(Map.of("role", "user", "content", prompt)));

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
        Map<String, Object> response = restTemplate.postForObject(
                "https://api.anthropic.com/v1/messages", entity, Map.class);

        if (response != null && response.containsKey("content")) {
            List<Map<String, Object>> content = (List<Map<String, Object>>) response.get("content");
            if (!content.isEmpty()) {
                return (String) content.get(0).get("text");
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private String callOpenAI(String prompt) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        Map<String, Object> body = Map.of(
                "model", "gpt-4o-mini",
                "max_tokens", 100,
                "messages", List.of(Map.of("role", "user", "content", prompt)));

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
        Map<String, Object> response = restTemplate.postForObject(
                "https://api.openai.com/v1/chat/completions", entity, Map.class);

        if (response != null && response.containsKey("choices")) {
            List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
            if (!choices.isEmpty()) {
                Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
                return (String) message.get("content");
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private String callOllama(String prompt) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = Map.of(
                "model", "llama3.2",
                "prompt", prompt,
                "stream", false);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
        Map<String, Object> response = restTemplate.postForObject(
                ollamaEndpoint + "/api/generate", entity, Map.class);

        if (response != null) {
            return (String) response.get("response");
        }
        return null;
    }
}
