package com.marketplace.identity.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:noreply@marketplace.local}")
    private String fromEmail;

    @Value("${app.frontend-url:http://localhost:4200}")
    private String frontendUrl;

    @Async
    public void sendVerificationEmail(String to, String token) {
        String subject = "Verify your email - Marketplace";
        String verificationUrl = frontendUrl + "/verify-email?token=" + token;

        String htmlContent = """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <style>
                    body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; line-height: 1.6; color: #1f2937; }
                    .container { max-width: 600px; margin: 0 auto; padding: 24px; }
                    .header { background: linear-gradient(135deg, #3b82f6, #1d4ed8); padding: 32px; text-align: center; border-radius: 12px 12px 0 0; }
                    .logo { color: white; font-size: 28px; font-weight: 700; letter-spacing: -0.5px; }
                    .content { background: white; padding: 32px; border: 1px solid #e5e7eb; border-top: none; }
                    .button { display: inline-block; background: #3b82f6; color: white; padding: 14px 28px; border-radius: 8px; text-decoration: none; font-weight: 600; margin: 16px 0; }
                    .footer { text-align: center; padding: 24px; color: #6b7280; font-size: 14px; }
                    .code { background: #f3f4f6; padding: 16px; border-radius: 8px; font-family: monospace; word-break: break-all; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <div class="logo">Marketplace</div>
                    </div>
                    <div class="content">
                        <h2 style="margin-top: 0;">Welcome to Marketplace!</h2>
                        <p>Thank you for registering. Please verify your email address to activate your account.</p>
                        <p style="text-align: center;">
                            <a href="%s" class="button">Verify Email</a>
                        </p>
                        <p>Or copy this link to your browser:</p>
                        <div class="code">%s</div>
                        <p style="color: #6b7280; font-size: 14px;">This link expires in 24 hours. If you didn't create an account, please ignore this email.</p>
                    </div>
                    <div class="footer">
                        <p>&copy; 2024 Marketplace. All rights reserved.</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(verificationUrl, verificationUrl);

        sendHtmlEmail(to, subject, htmlContent);
    }

    @Async
    public void sendPasswordResetEmail(String to, String token) {
        String subject = "Reset your password - Marketplace";
        String resetUrl = frontendUrl + "/reset-password?token=" + token;

        String htmlContent = """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <style>
                    body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; line-height: 1.6; color: #1f2937; }
                    .container { max-width: 600px; margin: 0 auto; padding: 24px; }
                    .header { background: linear-gradient(135deg, #3b82f6, #1d4ed8); padding: 32px; text-align: center; border-radius: 12px 12px 0 0; }
                    .logo { color: white; font-size: 28px; font-weight: 700; letter-spacing: -0.5px; }
                    .content { background: white; padding: 32px; border: 1px solid #e5e7eb; border-top: none; }
                    .button { display: inline-block; background: #3b82f6; color: white; padding: 14px 28px; border-radius: 8px; text-decoration: none; font-weight: 600; margin: 16px 0; }
                    .footer { text-align: center; padding: 24px; color: #6b7280; font-size: 14px; }
                    .code { background: #f3f4f6; padding: 16px; border-radius: 8px; font-family: monospace; word-break: break-all; }
                    .warning { background: #fef3c7; border: 1px solid #f59e0b; border-radius: 8px; padding: 16px; margin: 16px 0; color: #92400e; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <div class="logo">Marketplace</div>
                    </div>
                    <div class="content">
                        <h2 style="margin-top: 0;">Password Reset Request</h2>
                        <p>We received a request to reset your password. Click the button below to create a new password.</p>
                        <p style="text-align: center;">
                            <a href="%s" class="button">Reset Password</a>
                        </p>
                        <p>Or copy this link to your browser:</p>
                        <div class="code">%s</div>
                        <div class="warning">
                            <strong>Security Notice:</strong> This link expires in 1 hour. If you didn't request this, please ignore this email and your password will remain unchanged.
                        </div>
                    </div>
                    <div class="footer">
                        <p>&copy; 2024 Marketplace. All rights reserved.</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(resetUrl, resetUrl);

        sendHtmlEmail(to, subject, htmlContent);
    }

    private void sendHtmlEmail(String to, String subject, String htmlContent) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            mailSender.send(message);
            log.info("Email sent to: {}", to);
        } catch (MessagingException e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }
}