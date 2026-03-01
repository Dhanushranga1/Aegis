package com.aegis.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JPA entity representing an uploaded OpenAPI specification.
 *
 * <p>Active specifications are used by the reconciliation engine to determine
 * which endpoints are officially documented. Multiple specs can be active
 * simultaneously (e.g., for versioned APIs).</p>
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Entity
@Table(name = "api_specs")
@Data
@NoArgsConstructor
public class ApiSpec {

    /** Primary key, auto-incremented by the database. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Human-readable name for this specification, e.g. "User Service API". */
    @Column(nullable = false)
    private String name;

    /** Version label, e.g. "v1", "v2", "1.0.0". May be null. */
    @Column(length = 50)
    private String version;

    /** Full raw YAML or JSON content of the OpenAPI specification. */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    /** Timestamp when this specification was uploaded. */
    @Column(name = "uploaded_at", nullable = false, updatable = false)
    private LocalDateTime uploadedAt = LocalDateTime.now();

    /**
     * Whether this specification is included in reconciliation checks.
     * Set to false to deactivate without deleting.
     */
    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    /** Endpoints parsed from this specification. */
    @OneToMany(mappedBy = "spec")
    @ToString.Exclude
    private List<Endpoint> endpoints = new ArrayList<>();
}
