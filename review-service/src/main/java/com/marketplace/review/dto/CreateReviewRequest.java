package com.marketplace.review.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.UUID;

@Data
public class CreateReviewRequest {

    @NotNull(message = "productId is required")
    private UUID productId;

    @NotNull(message = "storeId is required")
    private UUID storeId;

    /** When present, the review is anchored to that specific order (proof of purchase). */
    private UUID orderId;

    @NotNull(message = "rating is required")
    @Min(value = 1, message = "rating must be between 1 and 5")
    @Max(value = 5, message = "rating must be between 1 and 5")
    private Integer rating;

    @Size(max = 255, message = "title must be at most 255 characters")
    private String title;

    @NotBlank(message = "content is required")
    @Size(max = 5000, message = "content must be at most 5000 characters")
    private String content;

    @Size(max = 200, message = "flagReason must be at most 200 characters")
    private String flagReason;
}
