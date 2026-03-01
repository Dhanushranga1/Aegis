package com.aegis.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Response DTO returned after successfully uploading and parsing an OpenAPI specification.
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Data
@AllArgsConstructor
public class SpecUploadResponse {

    /** Database ID of the created {@link com.aegis.model.ApiSpec} record. */
    private Long id;

    /** Human-readable name provided during upload. */
    private String name;

    /** Version label provided during upload. */
    private String version;

    /** Number of endpoints parsed and stored from the specification. */
    private int endpointsCount;

    /** Number of endpoints marked as deprecated in the specification. */
    private int deprecatedCount;

    /** Timestamp when the specification was stored. */
    private LocalDateTime uploadedAt;
}
