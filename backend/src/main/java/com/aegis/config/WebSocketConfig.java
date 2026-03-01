package com.aegis.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * WebSocket configuration enabling STOMP-based messaging for real-time alerts.
 *
 * <p>The frontend connects to {@code /ws} using the STOMP protocol and subscribes
 * to {@code /topic/alerts} to receive shadow API and deprecated-usage notifications
 * as they are detected in real time.</p>
 *
 * @author Aegis Development Team
 * @since 1.0.0
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    /**
     * Configures the STOMP message broker.
     *
     * <p>Enables a simple in-memory broker for the {@code /topic} prefix and
     * sets {@code /app} as the application destination prefix for messages
     * routed to {@code @MessageMapping} methods.</p>
     *
     * @param registry the message broker registry to configure
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic");
        registry.setApplicationDestinationPrefixes("/app");
    }

    /**
     * Registers the STOMP WebSocket endpoint at {@code /ws}.
     * SockJS fallback is enabled for clients that do not support native WebSocket.
     *
     * @param registry the STOMP endpoint registry
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")
                .withSockJS();
    }
}
