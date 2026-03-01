package com.aegis.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Response DTO for the dashboard summary endpoint.
 *
 * <p>Provides top-level metrics displayed in the Aegis dashboard header cards.</p>
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Data
@AllArgsConstructor
public class DashboardSummaryResponse {

    /** Total number of traffic log entries stored in the system. */
    private long totalTraffic;

    /** Number of shadow APIs that are currently unresolved. */
    private long shadowApisCount;

    /** Total number of deprecated-endpoint usage events recorded. */
    private long deprecatedUsageCount;

    /** Server timestamp when this summary was computed. */
    private LocalDateTime lastUpdated;
}
