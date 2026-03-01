package com.aegis.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * JPA entity storing a captured request/response sample for a shadow API.
 *
 * <p>Samples are collected automatically during traffic ingestion for shadow APIs
 * and are used by the {@code SpecGeneratorService} to infer JSON schemas for
 * auto-generated OpenAPI documentation. A maximum of 5 samples are retained
 * per shadow API to limit storage usage.</p>
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Entity
@Table(name = "shadow_api_samples")
@Data
@NoArgsConstructor
public class ShadowApiSample {

    /** Primary key, auto-incremented by the database. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The shadow API this sample belongs to. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shadow_api_id", nullable = false)
    @ToString.Exclude
    private ShadowApi shadowApi;

    /**
     * Raw JSON request body captured from the traffic log.
     * Null for requests without a body (GET, DELETE, HEAD).
     */
    @Column(name = "request_body", columnDefinition = "TEXT")
    private String requestBody;

    /**
     * Raw JSON response body captured from the traffic log.
     * Used to infer the response schema for documentation generation.
     */
    @Column(name = "response_body", columnDefinition = "TEXT")
    private String responseBody;

    /** HTTP response status code, e.g. 200, 201, 404. */
    @Column(name = "response_status")
    private Integer responseStatus;

    /** Timestamp when this sample was captured. */
    @Column(name = "captured_at", nullable = false, updatable = false)
    private LocalDateTime capturedAt = LocalDateTime.now();
}
