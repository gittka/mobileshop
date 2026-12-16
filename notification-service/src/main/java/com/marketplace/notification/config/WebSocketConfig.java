package com.marketplace.notification.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * Real-time channel: clients open a STOMP-over-SockJS session on
 * {@code /notifications/ws} (exposed through the gateway at that same path,
 * distinct from the messaging service's {@code /ws}) and subscribe to
 * {@code /topic/notifications/{userId}}. When a new notification row is
 * persisted, the service pushes its read view to that topic so an open tab
 * updates live. The socket is a read-only fan-out transport: every topic is
 * scoped to the subscribing user's own id and no notification is ever
 * created through it.
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic");
        registry.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/notifications/ws")
                .setAllowedOriginPatterns("*")
                .withSockJS();
    }
}
