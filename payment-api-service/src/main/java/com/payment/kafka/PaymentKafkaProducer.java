package com.payment.kafka;

import com.payment.dto.PaymentEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class PaymentKafkaProducer {

    private static final String TOPIC = "payment-initiation-topic";

    private final KafkaTemplate<String, PaymentEvent> kafkaTemplate;


    public PaymentKafkaProducer(KafkaTemplate<String, PaymentEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishPaymentEvent(PaymentEvent event) {

        kafkaTemplate.send(TOPIC, event.getTransactionId(), event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        System.out.println("Event sent successfully!");
                    } else {
                        System.out.println("Failed to send event: " + ex.getMessage());
                    }

                });
    }
}