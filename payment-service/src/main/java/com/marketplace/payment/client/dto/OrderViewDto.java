package com.marketplace.payment.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

/** Local view of an order as returned by the order service. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderViewDto {
    private UUID id;
    private UUID customerId;
    private UUID storeId;
    private String status;
    private BigDecimal totalAmount;
    private String currency;
}
