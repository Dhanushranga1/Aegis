package com.aegis.dto;

import com.aegis.model.PendingSpec;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO for a generated OpenAPI spec fragment awaiting user review.
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
public class PendingSpecResponse {

    /** Database ID of the pending spec record. */
    private Long id;

    /** ID of the shadow API for which this spec was generated. */
    private Long shadowApiId;

    /** The auto-generated OpenAPI 3.0 YAML fragment. */
    private String generatedSpec;

    /** Optional AI-generated one-sentence description of the endpoint. Null if AI is disabled. */
    private String aiDescription;

    /** Whether this spec has been approved and merged. */
    private boolean approved;

    /** Timestamp when this pending spec was generated. */
    private LocalDateTime createdAt;

    /**
     * Constructs a response DTO from a {@link PendingSpec} entity.
     *
     * @param entity the pending spec entity to convert
     * @return populated response DTO
     */
    public static PendingSpecResponse from(PendingSpec entity) {
        PendingSpecResponse dto = new PendingSpecResponse();
        dto.id = entity.getId();
        dto.shadowApiId = entity.getShadowApi().getId();
        dto.generatedSpec = entity.getGeneratedSpec();
        dto.aiDescription = entity.getAiDescription();
        dto.approved = entity.isApproved();
        dto.createdAt = entity.getCreatedAt();
        return dto;
    }
}
