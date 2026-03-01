package com.aegis.service;

import com.aegis.exception.ReconciliationException;
import com.aegis.model.DeprecatedUsage;
import com.aegis.model.Endpoint;
import com.aegis.model.ShadowApi;
import com.aegis.model.TrafficLog;
import com.aegis.repository.DeprecatedUsageRepository;
import com.aegis.repository.EndpointRepository;
import com.aegis.repository.ShadowApiRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Core reconciliation engine that compares traffic logs against active OpenAPI specifications.
 *
 * <p>Runs asynchronously after each traffic ingestion to avoid blocking the Kong log pipeline.
 * For each traffic log it determines whether the endpoint is:
 * <ul>
 *   <li>Documented and valid — no action taken</li>
 *   <li>Documented but deprecated — a {@link DeprecatedUsage} record is created and an alert broadcast</li>
 *   <li>Undocumented (shadow API) — a {@link ShadowApi} record is upserted and an alert broadcast</li>
 * </ul>
 * </p>
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Service
@Slf4j
public class ReconciliationService {

    @Autowired
    private EndpointRepository endpointRepository;

    @Autowired
    private ShadowApiRepository shadowApiRepository;

    @Autowired
    private DeprecatedUsageRepository deprecatedUsageRepository;

    @Autowired
    private AlertService alertService;

    /**
     * Reconciles a single traffic log entry against all active OpenAPI specifications.
     *
     * <p>This method is annotated with {@code @Async} and runs in the configured thread pool.
     * Failures are logged but do not propagate — the ingestion pipeline must not be blocked.</p>
     *
     * @param trafficLog the persisted traffic log to reconcile, must not be null
     */
    @Async
    @Transactional
    public void reconcile(TrafficLog trafficLog) {
        try {
            doReconcile(trafficLog);
        } catch (DataAccessException e) {
            log.error("Database error during reconciliation for log id={}", trafficLog.getId(), e);
            throw new ReconciliationException("Failed to reconcile traffic log id=" + trafficLog.getId(), e);
        } catch (Exception e) {
            log.error("Unexpected error during reconciliation for log id={}", trafficLog.getId(), e);
        }
    }

    private void doReconcile(TrafficLog trafficLog) {
        String method = trafficLog.getMethod();
        String normalizedPath = trafficLog.getNormalizedPath();

        if (normalizedPath == null) {
            log.warn("Traffic log id={} has null normalized path, skipping reconciliation", trafficLog.getId());
            return;
        }

        log.debug("Reconciling: {} {}", method, normalizedPath);

        List<Endpoint> matchingEndpoints = endpointRepository.findActiveByMethodAndPath(method, normalizedPath);

        if (matchingEndpoints.isEmpty()) {
            handleShadowApi(trafficLog, method, normalizedPath);
        } else {
            handleDocumentedEndpoint(trafficLog, matchingEndpoints);
        }
    }

    /**
     * Creates or updates a shadow API record for an undocumented endpoint.
     *
     * <p>If a shadow API record already exists for this method+path combination, it is
     * updated (hit count incremented, last_seen updated). Otherwise a new record is created.</p>
     *
     * @param trafficLog     the traffic log that triggered this detection
     * @param method         the HTTP method
     * @param normalizedPath the normalized path
     */
    private void handleShadowApi(TrafficLog trafficLog, String method, String normalizedPath) {
        Optional<ShadowApi> existing = shadowApiRepository.findByMethodAndPath(method, normalizedPath);
        ShadowApi shadowApi;

        if (existing.isPresent()) {
            shadowApi = existing.get();
            shadowApi.setHitCount(shadowApi.getHitCount() + 1);
            shadowApi.setLastSeen(LocalDateTime.now());
            shadowApiRepository.save(shadowApi);
            log.debug("Updated shadow API: {} {} (hits: {})", method, normalizedPath, shadowApi.getHitCount());
        } else {
            shadowApi = new ShadowApi();
            shadowApi.setMethod(method);
            shadowApi.setPath(normalizedPath);
            shadowApi.setFirstSeen(LocalDateTime.now());
            shadowApi.setLastSeen(LocalDateTime.now());
            shadowApi.setSeverity("HIGH");
            shadowApiRepository.save(shadowApi);
            log.info("New shadow API detected: {} {}", method, normalizedPath);
            alertService.broadcastShadowApi(shadowApi);
        }
    }

    /**
     * Checks if any matching endpoint is deprecated and records the deprecated usage.
     *
     * @param trafficLog        the traffic log to associate with the deprecated usage
     * @param matchingEndpoints the documented endpoints that matched the traffic log path
     */
    private void handleDocumentedEndpoint(TrafficLog trafficLog, List<Endpoint> matchingEndpoints) {
        for (Endpoint endpoint : matchingEndpoints) {
            if (endpoint.isDeprecated()) {
                DeprecatedUsage usage = new DeprecatedUsage();
                usage.setEndpoint(endpoint);
                usage.setTrafficLog(trafficLog);
                deprecatedUsageRepository.save(usage);

                log.info("Deprecated endpoint called: {} {}", endpoint.getMethod(), endpoint.getPath());
                alertService.broadcastDeprecatedUsage(endpoint);
            }
        }
    }
}
