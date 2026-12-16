package com.marketplace.payment.controller;

import com.marketplace.common.dto.ApiResponse;
import com.marketplace.common.security.JwtUserDetails;
import com.marketplace.payment.dto.CreatePaymentRequest;
import com.marketplace.payment.dto.PaymentDto;
import com.marketplace.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Tag(name = "Payment APIs", description = "Payment processing for marketplace")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    @Operation(summary = "Initiate a new payment",
            description = "Amounts from the request are ignored: the total is recomputed "
                    + "server-side from the referenced orders. The customer must own every "
                    + "referenced order and all orders must belong to the given store.")
    public ResponseEntity<ApiResponse<PaymentDto>> createPayment(
            @Valid @RequestBody CreatePaymentRequest request,
            @AuthenticationPrincipal JwtUserDetails user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(paymentService.createPayment(user, request)));
    }

    @GetMapping
    @Operation(summary = "List the current customer's payments")
    public ResponseEntity<ApiResponse<List<PaymentDto>>> myPayments(@AuthenticationPrincipal JwtUserDetails user) {
        return ResponseEntity.ok(ApiResponse.success(paymentService.getPaymentsByCustomer(user)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get payment status",
            description = "Only the owning customer (or an administrator) may read a payment.")
    public ResponseEntity<ApiResponse<PaymentDto>> getPayment(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtUserDetails user) {
        return ResponseEntity.ok(ApiResponse.success(paymentService.getPayment(user, id)));
    }

    @PostMapping("/{id}/simulate-complete")
    @Operation(summary = "DEMO ONLY: mark a pending payment as completed",
            description = "Explicitly simulated demonstration payment. It is never a real bank "
                    + "charge: the provider reference is prefixed SIMULATED- and the emitted "
                    + "payment.completed event carries simulated=true. Owned customer or admin only.")
    public ResponseEntity<ApiResponse<PaymentDto>> simulateComplete(
            @PathVariable Long id,
            @RequestParam(value = "method", required = false) String method,
            @AuthenticationPrincipal JwtUserDetails user) {
        return ResponseEntity.ok(ApiResponse.success(
                paymentService.simulatePaymentCompletion(user, id, method),
                "Payment completed (simulated demo payment, not a real bank charge)"));
    }

    @PostMapping("/{id}/simulate-fail")
    @Operation(summary = "DEMO ONLY: mark a pending payment as failed",
            description = "Explicitly simulated demonstration payment failure, e.g. a declined "
                    + "card in the demo. Emits payment.failed. Owned customer or admin only.")
    public ResponseEntity<ApiResponse<PaymentDto>> simulateFail(
            @PathVariable Long id,
            @RequestParam(value = "reason", required = false) String reason,
            @AuthenticationPrincipal JwtUserDetails user) {
        return ResponseEntity.ok(ApiResponse.success(
                paymentService.simulatePaymentFailure(user, id, reason),
                "Payment failed (simulated demo payment, not a real bank charge)"));
    }
}
