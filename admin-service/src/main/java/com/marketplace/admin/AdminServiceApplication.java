package com.marketplace.admin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Admin service entrypoint.
 *
 * <p>Central moderation, aggregation and auditing layer for the marketplace.
 * It does not own the store lifecycle itself — that lives in
 * store-service — but fronts it for administrators: the approval queue,
 * status-based moderation actions and platform stats are delegated to
 * store-service (the source of truth for a store), and every moderation
 * action is recorded in an audit trail owned by this service.
 *
 * <p>Role control is never granted here: a caller's ADMIN role is established
 * by the API gateway from the signed access token and forwarded as the
 * {@code X-User-Roles} trust header, so an administrator cannot self-promote.
 */
@SpringBootApplication
@EnableFeignClients
public class AdminServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AdminServiceApplication.class, args);
    }
}
