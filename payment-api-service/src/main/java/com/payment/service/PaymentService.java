package com.payment.service;

import com.payment.dto.PaymentEvent;
import com.payment.dto.PaymentRequest;
import com.payment.dto.PaymentResponse;
import com.payment.kafka.PaymentKafkaProducer;
import com.payment.model.PaymentTransaction;
import com.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentKafkaProducer kafkaProducer;

    @Transactional
    public PaymentResponse initiatePayment(PaymentRequest request) {
        String transactionId = generateTransactionId();

        PaymentTransaction transaction = PaymentTransaction.builder()
                .transactionId(transactionId)
                .senderUserId(request.getSenderUserId())
                .receiverUserId(request.getReceiverUserId())
                .amount(request.getAmount())
                .status("INITIATED")
                .build();

        PaymentTransaction saved = paymentRepository.save(transaction);


        PaymentEvent event = PaymentEvent.builder()
                .transactionId(transactionId)
                .senderUserId(request.getSenderUserId())
                .receiverUserId(request.getReceiverUserId())
                .amount(request.getAmount())
                .eventType("PAYMENT_INITIATED")
                .timestamp(LocalDateTime.now())
                .build();

        kafkaProducer.publishPaymentEvent(event);

        return PaymentResponse.builder()
                .transactionId(transactionId)
                .senderUserId(request.getSenderUserId())
                .receiverUserId(request.getReceiverUserId())
                .amount(request.getAmount())
                .status("INITIATED")
                .message("Payment initiated successfully. Processing asynchronously.")
                .createdAt(saved.getCreatedAt())
                .build();
    }

    public PaymentResponse getPaymentStatus(String transactionId) {
        PaymentTransaction tx = paymentRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found: " + transactionId));

        if (tx == null) {
            throw new RuntimeException("Transaction data corrupted: " + transactionId);
        }

        return PaymentResponse.builder()
                .transactionId(tx.getTransactionId())
                .senderUserId(tx.getSenderUserId())
                .receiverUserId(tx.getReceiverUserId())
                .amount(tx.getAmount())
                .status(tx.getStatus())
                .createdAt(tx.getCreatedAt())
                .build();
    }

    public List<PaymentTransaction> getPaymentsByUser(String userId) {
        if (userId == null || userId.isEmpty()) {
            throw new RuntimeException("UserId cannot be null or empty");
        }

        List<PaymentTransaction> outgoing = paymentRepository.findBySenderUserId(userId);
        List<PaymentTransaction> incoming = paymentRepository.findByReceiverUserId(userId);
        
        outgoing.addAll(incoming);
        return outgoing;
    }

    private String generateTransactionId() {
        return "TXN-" + UUID.randomUUID().toString().toUpperCase().substring(0, 12);
    }
}
