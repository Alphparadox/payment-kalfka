package com.payment.repository;

import com.payment.model.PaymentTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;


@Repository
public interface PaymentRepository extends JpaRepository<PaymentTransaction, Long> {

    Optional<PaymentTransaction> findByTransactionId(String transactionId);

    List<PaymentTransaction> findBySenderUserId(String senderUserId);

    List<PaymentTransaction> findByReceiverUserId(String receiverUserId);

    List<PaymentTransaction> findByStatus(String status);
}
