package com.marketplace.payment.repository;

import com.marketplace.payment.entity.OrderPayment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderPaymentRepository extends JpaRepository<OrderPayment, Long> {
    List<OrderPayment> findByPaymentId(Long paymentId);
}
