package com.aegis.dto;

import com.aegis.model.ShadowApi;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO representing a single shadow API entry in the dashboard table.
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
public class ShadowApiResponse {

    /** Database ID of the shadow API record. */
    private Long id;

    /** HTTP method, e.g. GET, POST. */
    private String method;

    /** Normalized path where the shadow API was detected, e.g. /api/internal/debug. */
    private String path;

    /** Timestamp of the first traffic hit on this endpoint. */
    private LocalDateTime firstSeen;

    /** Timestamp of the most recent traffic hit on this endpoint. */
    private LocalDateTime lastSeen;

    /** Total number of times this endpoint has been called. */
    private int hitCount;

    /** Risk classification: HIGH, MEDIUM, or LOW. */
    private String severity;

    /** Whether this shadow API has been acknowledged and resolved. */
    private boolean resolved;

    /**
     * Constructs a response DTO from a {@link ShadowApi} entity.
     *
     * @param entity the shadow API entity to convert
     * @return populated response DTO
     */
    public static ShadowApiResponse from(ShadowApi entity) {
        ShadowApiResponse dto = new ShadowApiResponse();
        dto.id = entity.getId();
        dto.method = entity.getMethod();
        dto.path = entity.getPath();
        dto.firstSeen = entity.getFirstSeen();
        dto.lastSeen = entity.getLastSeen();
        dto.hitCount = entity.getHitCount();
        dto.severity = entity.getSeverity();
        dto.resolved = entity.isResolved();
        return dto;
    }
}
