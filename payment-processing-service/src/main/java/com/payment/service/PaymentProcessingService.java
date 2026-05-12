package com.payment.service;

import com.payment.dto.PaymentEvent;
import com.payment.dto.PaymentResultEvent;
import com.payment.model.PaymentTransaction;
import com.payment.model.UserAccount;
import com.payment.repository.PaymentTransactionRepository;
import com.payment.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentProcessingService {

    private static final String PAYMENT_RESULT_TOPIC = "payment-result-topic";

    private final PaymentTransactionRepository transactionRepository;
    private final UserAccountRepository userAccountRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Transactional
    public void processPayment(PaymentEvent event) {

        String status = "SUCCESS";
        String failureReason = null;

        try {

            performBalanceCheck(event);
            executePayment(event);

        } catch (Exception e) {

            status = "FAILED";
            failureReason = e.getMessage();
        }

        updateTransactionStatus(event.getTransactionId(), status);

        publishResultEvent(event, status, failureReason);
    }

    private void performBalanceCheck(PaymentEvent event) {

        UserAccount senderAccount = userAccountRepository.findByUserId(event.getSenderUserId());

        if (senderAccount == null) {
            throw new RuntimeException("User account not found");
        }

        if (senderAccount.getBalance() == null) {
            throw new RuntimeException("Account balance corrupted");
        }

        if (senderAccount.getBalance().compareTo(event.getAmount()) < 0) {
            throw new RuntimeException("Insufficient funds");
        }
    }

    private void executePayment(PaymentEvent event) {

        UserAccount senderAccount = userAccountRepository.findByUserId(event.getSenderUserId());

        if (senderAccount == null) {
            throw new RuntimeException("Sender account not found");
        }

        UserAccount receiverAccount = userAccountRepository.findByUserId(event.getReceiverUserId());

        if (receiverAccount == null) {
            throw new RuntimeException("Receiver account not found");
        }

        BigDecimal newSenderBalance = senderAccount.getBalance().subtract(event.getAmount());

        BigDecimal newReceiverBalance = receiverAccount.getBalance().add(event.getAmount());

        senderAccount.setBalance(newSenderBalance);
        receiverAccount.setBalance(newReceiverBalance);

        userAccountRepository.save(senderAccount);
        userAccountRepository.save(receiverAccount);
    }

    private void updateTransactionStatus(String transactionId, String status) {

        PaymentTransaction transaction = transactionRepository.findByTransactionId(transactionId);

        if (transaction == null) {
            throw new RuntimeException("Transaction not found");
        }

        transaction.setStatus(status);
        transaction.setUpdatedAt(LocalDateTime.now());

        transactionRepository.save(transaction);
    }

    private void publishResultEvent(PaymentEvent event, String status, String failureReason) {

        PaymentResultEvent resultEvent = PaymentResultEvent.builder()
                .transactionId(event.getTransactionId())
                .senderUserId(event.getSenderUserId())
                .receiverUserId(event.getReceiverUserId())
                .amount(event.getAmount())
                .status(status)
                .failureReason(failureReason)
                .eventType("PAYMENT_PROCESSED")
                .timestamp(LocalDateTime.now())
                .build();

        kafkaTemplate.send(PAYMENT_RESULT_TOPIC, event.getTransactionId(), resultEvent);
    }
}