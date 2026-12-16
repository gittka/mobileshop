package com.marketplace.payment.repository;

import com.marketplace.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByCustomerId(UUID customerId);
    List<Payment> findByStoreId(UUID storeId);
    List<Payment> findByStatus(Payment.PaymentStatus status);
    Optional<Payment> findByMerchantRef(String merchantRef);
}
