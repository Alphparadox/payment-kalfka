package com.payment.kafka;

import com.payment.dto.PaymentEvent;
import com.payment.service.PaymentProcessingService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class PaymentEventConsumer {

    private final PaymentProcessingService processingService;

    @KafkaListener(
            topics = "payment-initiation-topic",
            groupId = "payment-processing-group"
    )
    public void consumePaymentEvent(@Payload PaymentEvent event) {

        processingService.processPayment(event);
    }
}