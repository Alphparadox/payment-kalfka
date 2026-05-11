package com.payment.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

/**
 * Data Transfer Object for incoming payment requests.
 * Keeps the API contract separate from the database model.
 */
@Data
public class PaymentRequest {

    @NotBlank(message = "senderUserId is required")
    private String senderUserId;

    @NotBlank(message = "receiverUserId is required")
    private String receiverUserId;

    @NotNull(message = "amount is required")
    @DecimalMin(value = "0.01", message = "amount must be greater than 0")
    private BigDecimal amount;



}
