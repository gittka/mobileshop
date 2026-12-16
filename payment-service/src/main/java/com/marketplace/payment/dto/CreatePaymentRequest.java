package com.marketplace.payment.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePaymentRequest {

    @NotNull(message = "Store ID is required")
    private UUID storeId;

    @NotNull(message = "Order references are required")
    @Size(min = 1, message = "At least one order reference is required")
    private List<OrderReference> orders;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Payment amount must be greater than zero")
    private BigDecimal amount;

    private String currency;

    private String customerNote;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderReference {
        @NotNull(message = "Order ID is required")
        private UUID orderId;

        private BigDecimal paymentAmount;
    }
}
