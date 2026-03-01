package com.aegis.controller;

import com.aegis.dto.DashboardSummaryResponse;
import com.aegis.dto.DeprecatedUsageResponse;
import com.aegis.dto.ShadowApiResponse;
import com.aegis.model.ShadowApi;
import com.aegis.repository.DeprecatedUsageRepository;
import com.aegis.repository.ShadowApiRepository;
import com.aegis.repository.TrafficLogRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller providing dashboard data for the Aegis frontend.
 *
 * <p>All endpoints require JWT authentication. They aggregate data from the
 * database and return structured response DTOs for the dashboard UI.</p>
 *
 * <p>Endpoints:
 * <ul>
 *   <li>{@code GET /api/dashboard/summary} — top-level metrics</li>
 *   <li>{@code GET /api/dashboard/shadow-apis} — list of detected shadow APIs</li>
 *   <li>{@code GET /api/dashboard/deprecated-usage} — deprecated endpoint usage</li>
 * </ul>
 * </p>
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/dashboard")
@Slf4j
public class DashboardController {

    @Autowired
    private TrafficLogRepository trafficLogRepository;

    @Autowired
    private ShadowApiRepository shadowApiRepository;

    @Autowired
    private DeprecatedUsageRepository deprecatedUsageRepository;

    @Autowired
    private EntityManager entityManager;

    /**
     * Returns a summary of the platform's current state: traffic volume, alert counts.
     *
     * @return 200 OK with {@link DashboardSummaryResponse}
     */
    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryResponse> getSummary() {
        long totalTraffic = trafficLogRepository.countAll();
        long shadowApisCount = shadowApiRepository.countByResolvedFalse();
        long deprecatedUsageCount = deprecatedUsageRepository.countAll();

        log.debug("Dashboard summary: traffic={}, shadowApis={}, deprecated={}",
                totalTraffic, shadowApisCount, deprecatedUsageCount);

        return ResponseEntity.ok(new DashboardSummaryResponse(
                totalTraffic, shadowApisCount, deprecatedUsageCount, LocalDateTime.now()));
    }

    /**
     * Returns a list of detected shadow APIs, optionally filtered by resolved status.
     *
     * @param resolved if {@code false} (default), returns only unresolved shadow APIs;
     *                 if {@code true}, returns all including resolved ones
     * @return 200 OK with list of {@link ShadowApiResponse}
     */
    @GetMapping("/shadow-apis")
    public ResponseEntity<List<ShadowApiResponse>> getShadowApis(
            @RequestParam(defaultValue = "false") boolean resolved) {

        List<ShadowApi> shadowApis = resolved
                ? shadowApiRepository.findAll()
                : shadowApiRepository.findByResolvedFalse();

        List<ShadowApiResponse> response = shadowApis.stream()
                .map(ShadowApiResponse::from)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    /**
     * Returns aggregated deprecated-endpoint usage statistics.
     *
     * <p>Groups usage by endpoint (method + path) and returns the total call count
     * and timestamp of the most recent call for each deprecated endpoint.</p>
     *
     * @return 200 OK with list of {@link DeprecatedUsageResponse}
     */
    @GetMapping("/deprecated-usage")
    public ResponseEntity<List<DeprecatedUsageResponse>> getDeprecatedUsage() {
        TypedQuery<Object[]> query = entityManager.createQuery(
                "SELECT e.method, e.path, COUNT(d), MAX(d.detectedAt) " +
                "FROM DeprecatedUsage d JOIN d.endpoint e " +
                "GROUP BY e.method, e.path " +
                "ORDER BY COUNT(d) DESC",
                Object[].class);

        List<DeprecatedUsageResponse> response = query.getResultList().stream()
                .map(row -> new DeprecatedUsageResponse(
                        (String) row[0],
                        (String) row[1],
                        (Long) row[2],
                        (LocalDateTime) row[3]))
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }
}
