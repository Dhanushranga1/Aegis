package com.aegis.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * JPA entity representing a shadow API — an HTTP endpoint detected in traffic
 * that is not present in any active OpenAPI specification.
 *
 * <p>Shadow APIs are upserted on every reconciliation cycle: if the same
 * method+path is seen again, the {@code hitCount} and {@code lastSeen} fields
 * are updated rather than creating a duplicate record.</p>
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Entity
@Table(name = "shadow_apis")
@Data
@NoArgsConstructor
public class ShadowApi {

    /** Primary key, auto-incremented by the database. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** HTTP method of the undocumented endpoint, e.g. GET, POST. */
    @Column(nullable = false, length = 10)
    private String method;

    /**
     * Normalized path of the undocumented endpoint, e.g. {@code /api/internal/debug}.
     * IDs in the path are already replaced before this record is created.
     */
    @Column(nullable = false, length = 500)
    private String path;

    /** Timestamp when this endpoint was first observed in traffic. */
    @Column(name = "first_seen", nullable = false)
    private LocalDateTime firstSeen;

    /** Timestamp of the most recent traffic hit on this endpoint. */
    @Column(name = "last_seen", nullable = false)
    private LocalDateTime lastSeen;

    /** Total number of times this undocumented endpoint has been called. */
    @Column(name = "hit_count", nullable = false)
    private int hitCount = 1;

    /**
     * Risk classification assigned at detection time.
     * Possible values: HIGH (default), MEDIUM, LOW.
     */
    @Column(nullable = false, length = 20)
    private String severity = "HIGH";

    /**
     * Whether this shadow API has been acknowledged and resolved.
     * Set to true after documentation is approved or the endpoint is removed.
     */
    @Column(nullable = false)
    private boolean resolved = false;

    /** Timestamp when this record was first created. */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
