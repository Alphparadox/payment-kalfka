package com.payment.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;


@Data
@Builder
public class PaymentEvent {
    private String transactionId;
    private String senderUserId;
    private String receiverUserId;
    private BigDecimal amount;
    private String eventType;
    private LocalDateTime timestamp;
}
