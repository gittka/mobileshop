package com.marketplace.identity.util;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Utility to generate BCrypt hashes for seed data passwords.
 * Run with: mvn test -Dtest=BCryptHashGenerator
 */
public class BCryptHashGenerator {

    @Test
    void generateHashes() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

        String sellerHash = encoder.encode("Seller@123");
        String customerHash = encoder.encode("Customer@123");

        System.out.println("HASHES>>>");
        System.out.println("SELLER_HASH=" + sellerHash);
        System.out.println("CUSTOMER_HASH=" + customerHash);
        System.out.println("SELLER_MATCHES=" + encoder.matches("Seller@123", sellerHash));
        System.out.println("CUSTOMER_MATCHES=" + encoder.matches("Customer@123", customerHash));
        System.out.println("HASHES_END<<<");
    }
}