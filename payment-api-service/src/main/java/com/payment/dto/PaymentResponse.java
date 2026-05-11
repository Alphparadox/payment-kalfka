package com.payment.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class PaymentResponse {
    private String transactionId;
    private String senderUserId;
    private String receiverUserId;
    private BigDecimal amount;
    private String status;
    private String message;
    private LocalDateTime createdAt;
}
