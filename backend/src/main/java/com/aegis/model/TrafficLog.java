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
 * JPA entity representing a single HTTP request logged by Kong Gateway.
 *
 * <p>Traffic logs are forwarded to Aegis by Kong's HTTP log plugin and are
 * the primary input for shadow API detection. Both the raw path (as sent by the
 * client) and the normalized path (with IDs replaced) are stored to support
 * efficient endpoint matching.</p>
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Entity
@Table(name = "traffic_logs")
@Data
@NoArgsConstructor
public class TrafficLog {

    /** Primary key, auto-incremented by the database. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** HTTP method of the request, e.g. GET, POST. Always stored uppercase. */
    @Column(nullable = false, length = 10)
    private String method;

    /** Raw request path as received by Kong, e.g. {@code /users/123}. */
    @Column(nullable = false, length = 500)
    private String path;

    /**
     * Normalized path with numeric IDs and UUIDs replaced by {@code {id}},
     * e.g. {@code /users/{id}}. Used for matching against OpenAPI spec paths.
     */
    @Column(name = "normalized_path", length = 500)
    private String normalizedPath;

    /** HTTP response status code returned by the upstream service. */
    @Column(name = "status_code")
    private Integer statusCode;

    /** Client IP address as reported by Kong. */
    @Column(name = "client_ip", length = 50)
    private String clientIp;

    /** Timestamp when Kong processed the request (from Kong's {@code started_at} field). */
    @Column(nullable = false)
    private LocalDateTime timestamp;

    /** Timestamp when this record was inserted into the database. */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
