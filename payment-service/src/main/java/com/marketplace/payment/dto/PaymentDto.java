package com.marketplace.payment.dto;

import com.marketplace.payment.entity.Payment;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDto {
    private Long id;
    private String merchantRef;
    private BigDecimal amount;
    private String currency;
    private Payment.PaymentStatus status;
    private String providerTransactionId;
    private String gatewayUrl;
    private String gatewayMethod;
    private String gatewayDomain;
    private String gatewayData;
    private List<OrderPaymentDto> orders;
    private String customerNote;
    private Instant createdAt;
    private Instant updatedAt;
}
