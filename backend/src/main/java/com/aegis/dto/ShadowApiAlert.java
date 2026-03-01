package com.aegis.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * WebSocket message payload broadcast to connected dashboard clients when
 * a shadow API or deprecated-endpoint usage is detected.
 *
 * <p>Messages are sent to the STOMP topic {@code /topic/alerts} and processed
 * by the frontend's {@code websocket.ts} client to display real-time toast
 * notifications.</p>
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ShadowApiAlert {

    /**
     * Alert type discriminator.
     * Possible values: {@code SHADOW_API}, {@code DEPRECATED_USAGE}.
     */
    private String type;

    /** HTTP method of the detected endpoint, e.g. GET, POST. */
    private String method;

    /** Normalized path of the detected endpoint. */
    private String path;

    /** Timestamp when the alert was generated. */
    private LocalDateTime timestamp;

    /**
     * Risk severity level for shadow API alerts.
     * Possible values: HIGH, MEDIUM, LOW.
     * Null for DEPRECATED_USAGE alerts.
     */
    private String severity;
}
