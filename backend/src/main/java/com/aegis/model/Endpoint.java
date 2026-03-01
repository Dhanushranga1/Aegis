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
 * JPA entity representing a single HTTP endpoint parsed from an OpenAPI specification.
 *
 * <p>Each endpoint records its HTTP method, path pattern (as defined in the spec, e.g.
 * {@code /users/{id}}), and whether it is marked as deprecated. Endpoints are used
 * by the reconciliation engine for traffic matching.</p>
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Entity
@Table(name = "endpoints")
@Data
@NoArgsConstructor
public class Endpoint {

    /** Primary key, auto-incremented by the database. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The specification this endpoint belongs to. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "spec_id", nullable = false)
    @ToString.Exclude
    private ApiSpec spec;

    /** HTTP method, e.g. GET, POST, PUT, DELETE, PATCH. Always stored uppercase. */
    @Column(nullable = false, length = 10)
    private String method;

    /**
     * Path pattern as defined in the OpenAPI spec, e.g. {@code /users/{id}}.
     * This is used for matching against normalized traffic log paths.
     */
    @Column(nullable = false, length = 500)
    private String path;

    /**
     * Whether this endpoint is marked {@code deprecated: true} in the OpenAPI spec.
     * Traffic hitting deprecated endpoints generates a deprecation warning.
     */
    @Column(name = "is_deprecated", nullable = false)
    private boolean isDeprecated = false;

    /** Timestamp when this endpoint record was created. */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
