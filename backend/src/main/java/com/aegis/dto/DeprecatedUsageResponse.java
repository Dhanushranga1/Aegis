package com.aegis.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Response DTO representing aggregated usage statistics for a deprecated API endpoint.
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Data
@AllArgsConstructor
public class DeprecatedUsageResponse {

    /** HTTP method of the deprecated endpoint. */
    private String method;

    /** Path of the deprecated endpoint as defined in the OpenAPI spec. */
    private String path;

    /** Total number of times this deprecated endpoint has been called. */
    private long usageCount;

    /** Timestamp of the most recent call to this deprecated endpoint. */
    private LocalDateTime lastUsed;
}
