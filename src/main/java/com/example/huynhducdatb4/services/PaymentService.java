package com.example.huynhducdatb4.services;

import com.example.huynhducdatb4.entities.Invoice;
import com.example.huynhducdatb4.entities.Payment;
import com.example.huynhducdatb4.entities.TransactionHistory;
import com.example.huynhducdatb4.entities.User;
import com.example.huynhducdatb4.repositories.IPaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentService {
    private final IPaymentRepository paymentRepository;
    private final TransactionHistoryService transactionHistoryService;

    public Payment createPayment(Invoice invoice, User user, Double amount,
                                 Payment.PaymentMethod paymentMethod) {
        Payment payment = Payment.builder()
                .invoice(invoice)
                .user(user)
                .amount(amount)
                .paymentMethod(paymentMethod)
                .status(Payment.PaymentStatus.PENDING)
                .transactionId(generateTransactionId())
                .paymentDate(new Date())
                .build();
        return paymentRepository.save(payment);
    }

    public Optional<Payment> findById(Long id) {
        return paymentRepository.findById(id);
    }

    public Optional<Payment> findByTransactionId(String transactionId) {
        return paymentRepository.findByTransactionId(transactionId);
    }

    public List<Payment> findByInvoiceId(Long invoiceId) {
        return paymentRepository.findByInvoiceId(invoiceId);
    }

    public List<Payment> findByUserId(Long userId) {
        return paymentRepository.findByUserId(userId);
    }

    public Payment updatePaymentStatus(Long paymentId, Payment.PaymentStatus status) {
        Optional<Payment> paymentOpt = paymentRepository.findById(paymentId);
        if (paymentOpt.isPresent()) {
            Payment payment = paymentOpt.get();
            payment.setStatus(status);
            return paymentRepository.save(payment);
        }
        throw new RuntimeException("Payment not found with id: " + paymentId);
    }

    public Payment processPayment(Long paymentId, Payment.PaymentStatus status, String description) {
        Optional<Payment> paymentOpt = paymentRepository.findById(paymentId);
        if (paymentOpt.isPresent()) {
            Payment payment = paymentOpt.get();
            payment.setStatus(status);
            payment.setDescription(description);
            return paymentRepository.save(payment);
        }
        throw new RuntimeException("Payment not found with id: " + paymentId);
    }

    public boolean processPaymentSimulation(Payment payment) {
        // Simulate payment processing (in real world, integrate with payment gateway)
        // For demo: randomly accept payment (90% success rate)
        boolean success = Math.random() > 0.1;
        if (success) {
            payment.setStatus(Payment.PaymentStatus.SUCCESS);
            payment.setDescription("Payment processed successfully");
            paymentRepository.save(payment);
            
            // Create transaction history record
            if (payment.getInvoice() != null && payment.getUser() != null) {
                transactionHistoryService.recordTransaction(
                    payment.getUser(),
                    payment.getInvoice(),
                    payment.getAmount(),
                    payment.getPaymentMethod().toString(),
                    null, // no promotion code
                    0.0,  // no discount
                    TransactionHistory.TransactionStatus.COMPLETED
                );
            }
        } else {
            payment.setStatus(Payment.PaymentStatus.FAILED);
            payment.setDescription("Payment processing failed");
            paymentRepository.save(payment);
            
            // Create failed transaction history record
            if (payment.getInvoice() != null && payment.getUser() != null) {
                transactionHistoryService.recordTransaction(
                    payment.getUser(),
                    payment.getInvoice(),
                    payment.getAmount(),
                    payment.getPaymentMethod().toString(),
                    null, // no promotion code
                    0.0,  // no discount
                    TransactionHistory.TransactionStatus.FAILED
                );
            }
        }
        return success;
    }

    private String generateTransactionId() {
        return "TXN-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
