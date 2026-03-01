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
 * JPA entity recording a single instance of traffic hitting a deprecated API endpoint.
 *
 * <p>A new record is created each time the reconciliation service detects a traffic log
 * that matches an endpoint marked {@code deprecated: true} in the active OpenAPI spec.
 * These records are aggregated for the deprecated-usage dashboard view.</p>
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Entity
@Table(name = "deprecated_usage")
@Data
@NoArgsConstructor
public class DeprecatedUsage {

    /** Primary key, auto-incremented by the database. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The deprecated endpoint that was called. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "endpoint_id", nullable = false)
    @ToString.Exclude
    private Endpoint endpoint;

    /** The traffic log entry that triggered this deprecation warning. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "traffic_log_id", nullable = false)
    @ToString.Exclude
    private TrafficLog trafficLog;

    /** Timestamp when this deprecated usage was detected. */
    @Column(name = "detected_at", nullable = false, updatable = false)
    private LocalDateTime detectedAt = LocalDateTime.now();
}
