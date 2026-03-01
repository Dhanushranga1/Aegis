package com.aegis.service;

import com.aegis.dto.KongLogRequest;
import com.aegis.model.TrafficLog;
import com.aegis.repository.TrafficLogRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.regex.Pattern;

/**
 * Service responsible for receiving and persisting Kong Gateway traffic logs.
 *
 * <p>Each incoming log is normalized (numeric IDs and UUIDs in the path are replaced
 * with {@code {id}} placeholders) and persisted before triggering asynchronous
 * reconciliation against registered OpenAPI specifications.</p>
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Service
@Slf4j
public class TrafficIngestionService {

    private static final Pattern NUMERIC_ID_PATTERN = Pattern.compile("/\\d+(?=/|$)");
    private static final Pattern UUID_PATTERN = Pattern.compile(
            "/[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}(?=/|$)");

    @Autowired
    private TrafficLogRepository trafficLogRepository;

    @Autowired
    private ReconciliationService reconciliationService;

    @Autowired
    private SampleCaptureService sampleCaptureService;

    /**
     * Ingests a single Kong traffic log entry.
     *
     * <p>Steps performed:
     * <ol>
     *   <li>Extract and normalize the request path</li>
     *   <li>Persist the {@link TrafficLog} to the database</li>
     *   <li>Trigger async reconciliation against active OpenAPI specs</li>
     *   <li>Trigger async sample capture if the path is a shadow API</li>
     * </ol>
     * </p>
     *
     * @param request the parsed Kong HTTP log plugin payload
     * @return the persisted {@link TrafficLog} entity
     */
    public TrafficLog ingest(KongLogRequest request) {
        String rawPath = extractPath(request);
        String normalizedPath = normalizePath(rawPath);
        String method = extractMethod(request);

        log.debug("Ingesting traffic: {} {} (normalized: {})", method, rawPath, normalizedPath);

        TrafficLog log = buildTrafficLog(request, rawPath, normalizedPath, method);
        TrafficLog saved = trafficLogRepository.save(log);

        reconciliationService.reconcile(saved);
        sampleCaptureService.captureSampleIfNeeded(saved, request);

        return saved;
    }

    /**
     * Normalizes a raw request path by replacing variable segments with {@code {id}}.
     *
     * <p>Replacements applied in order:
     * <ol>
     *   <li>UUID segments: {@code /a1b2c3d4-...} → {@code /{id}}</li>
     *   <li>Numeric segments: {@code /123} → {@code /{id}}</li>
     * </ol>
     * </p>
     *
     * @param rawPath the raw path from the Kong log, e.g. {@code /users/123/orders/a1b2-...}
     * @return normalized path, e.g. {@code /users/{id}/orders/{id}}
     */
    public String normalizePath(String rawPath) {
        if (rawPath == null) {
            return null;
        }
        // Remove query string before normalization
        String pathOnly = rawPath.contains("?") ? rawPath.substring(0, rawPath.indexOf('?')) : rawPath;

        String normalized = UUID_PATTERN.matcher(pathOnly).replaceAll("/{id}");
        normalized = NUMERIC_ID_PATTERN.matcher(normalized).replaceAll("/{id}");

        return normalized;
    }

    private TrafficLog buildTrafficLog(KongLogRequest request, String rawPath,
            String normalizedPath, String method) {
        TrafficLog trafficLog = new TrafficLog();
        trafficLog.setMethod(method);
        trafficLog.setPath(rawPath);
        trafficLog.setNormalizedPath(normalizedPath);
        trafficLog.setStatusCode(request.getResponse() != null ? request.getResponse().getStatus() : null);
        trafficLog.setClientIp(request.getClientIp());
        trafficLog.setTimestamp(parseTimestamp(request.getStartedAt()));
        return trafficLog;
    }

    private String extractPath(KongLogRequest request) {
        if (request.getRequest() == null || request.getRequest().getUri() == null) {
            return "/unknown";
        }
        return request.getRequest().getUri();
    }

    private String extractMethod(KongLogRequest request) {
        if (request.getRequest() == null || request.getRequest().getMethod() == null) {
            return "GET";
        }
        return request.getRequest().getMethod().toUpperCase();
    }

    private LocalDateTime parseTimestamp(Long epochMillis) {
        if (epochMillis == null) {
            return LocalDateTime.now();
        }
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneOffset.UTC);
    }
}
