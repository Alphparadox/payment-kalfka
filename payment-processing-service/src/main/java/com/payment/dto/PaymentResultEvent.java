package com.payment.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;


@Data
@Builder
public class PaymentResultEvent {
    private String transactionId;
    private String userId;
    private BigDecimal amount;
    private String currency;
    private String status;         
    private String failureReason;  
    private String eventType;       
    private LocalDateTime timestamp;
}
