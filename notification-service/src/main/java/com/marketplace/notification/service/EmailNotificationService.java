package com.marketplace.notification.service;

import com.marketplace.notification.entity.Notification;
import com.marketplace.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Best-effort e-mail fan-out. Sending is asynchronous and failure-tolerant:
 * an unreachable SMTP relay (or a recipient that bounced) must never make
 * a Kafka record be redelivered — the in-app notification is the source of
 * truth and is already persisted by the time this runs.
 *
 * <p>The SMTP host is provided by the containerized MailHog (Mailpit) in
 * the compose stack; outside of that environment e-mail delivery simply
 * fails quietly and is logged.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailNotificationService {

    private final JavaMailSender mailSender;
    private final NotificationRepository notificationRepository;

    @Async
    public void sendBestEffort(Notification notification, String to) {
        try {
            org.springframework.mail.SimpleMailMessage message = new org.springframework.mail.SimpleMailMessage();
            message.setTo(to);
            message.setSubject(notification.getTitle());
            StringBuilder body = new StringBuilder();
            body.append(notification.getBody());
            if (notification.getLink() != null && !notification.getLink().isBlank()) {
                body.append(System.lineSeparator()).append("Open the marketplace to see details: ").append(notification.getLink());
            }
            message.setText(body.toString());
            mailSender.send(message);
            notificationRepository.markEmailSent(notification.getId());
            log.info("Notification {} e-mail delivered to {}", notification.getId(), to);
        } catch (RuntimeException e) {
            // Intentionally swallowed: e-mail is best-effort, the in-app
            // row stays the source of truth.
            log.warn("Best-effort e-mail for notification {} to {} failed: {}",
                    notification.getId(), to, e.getMessage());
        }
    }
}
