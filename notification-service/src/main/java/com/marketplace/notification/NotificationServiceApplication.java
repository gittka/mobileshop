package com.marketplace.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Notification service.
 *
 * <p>Consumes domain events (orders, payments, reviews, messages) from Kafka,
 * persists one in-app notification per recipient and fans out a best-effort
 * email + WebSocket push. Recipient email addresses are resolved from the
 * identity service through an internal, token-protected endpoint.
 */
@SpringBootApplication
@EnableAsync
@EnableFeignClients
public class NotificationServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}
