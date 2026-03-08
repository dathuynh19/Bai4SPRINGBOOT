package com.example.huynhducdatb4.repositories;

import com.example.huynhducdatb4.entities.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IPaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByInvoiceId(Long invoiceId);
    Optional<Payment> findByTransactionId(String transactionId);
    List<Payment> findByUserId(Long userId);
}
