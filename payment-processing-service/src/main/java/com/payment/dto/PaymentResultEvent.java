package com.payment.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Event published after payment processing is complete.
 * Contains the result of the payment transaction.
 */
@Data
@Builder
public class PaymentResultEvent {
    private String transactionId;
    private String senderUserId;
    private String receiverUserId;
    private BigDecimal amount;
    private String status;
    private String failureReason;
    private String eventType;
    private LocalDateTime timestamp;
}
