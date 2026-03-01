package com.aegis.service;

import com.aegis.dto.ShadowApiAlert;
import com.aegis.model.Endpoint;
import com.aegis.model.ShadowApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Service that broadcasts real-time alerts to connected dashboard clients via WebSocket.
 *
 * <p>Uses STOMP over WebSocket to send alert messages to the {@code /topic/alerts} topic.
 * All connected frontend clients that have subscribed to this topic will receive the
 * alerts immediately, enabling real-time toast notifications in the dashboard.</p>
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Service
@Slf4j
public class AlertService {

    private static final String ALERT_TOPIC = "/topic/alerts";

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    /**
     * Broadcasts a shadow API detection alert to all connected clients.
     *
     * @param shadowApi the newly detected or updated shadow API
     */
    public void broadcastShadowApi(ShadowApi shadowApi) {
        ShadowApiAlert alert = new ShadowApiAlert(
                "SHADOW_API",
                shadowApi.getMethod(),
                shadowApi.getPath(),
                LocalDateTime.now(),
                shadowApi.getSeverity()
        );

        log.info("Broadcasting shadow API alert: {} {}", shadowApi.getMethod(), shadowApi.getPath());
        messagingTemplate.convertAndSend(ALERT_TOPIC, alert);
    }

    /**
     * Broadcasts a deprecated endpoint usage alert to all connected clients.
     *
     * @param endpoint the deprecated endpoint that was called
     */
    public void broadcastDeprecatedUsage(Endpoint endpoint) {
        ShadowApiAlert alert = new ShadowApiAlert(
                "DEPRECATED_USAGE",
                endpoint.getMethod(),
                endpoint.getPath(),
                LocalDateTime.now(),
                null
        );

        log.info("Broadcasting deprecated usage alert: {} {}", endpoint.getMethod(), endpoint.getPath());
        messagingTemplate.convertAndSend(ALERT_TOPIC, alert);
    }
}
