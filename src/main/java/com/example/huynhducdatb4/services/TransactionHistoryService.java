package com.example.huynhducdatb4.services;

import com.example.huynhducdatb4.entities.Invoice;
import com.example.huynhducdatb4.entities.TransactionHistory;
import com.example.huynhducdatb4.entities.User;
import com.example.huynhducdatb4.repositories.ITransactionHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class TransactionHistoryService {
    private final ITransactionHistoryRepository transactionHistoryRepository;

    public TransactionHistory save(TransactionHistory transactionHistory) {
        return transactionHistoryRepository.save(transactionHistory);
    }

    public Optional<TransactionHistory> findById(Long id) {
        return transactionHistoryRepository.findById(id);
    }

    public List<TransactionHistory> findByUser(User user) {
        return transactionHistoryRepository.findByUserOrderByTransactionDateDesc(user);
    }

    public List<TransactionHistory> findByUserAndDateRange(User user, Date startDate, Date endDate) {
        return transactionHistoryRepository.findByUserAndTransactionDateBetweenOrderByTransactionDateDesc(
                user, startDate, endDate);
    }

    public List<TransactionHistory> findByUserAndStatus(User user, TransactionHistory.TransactionStatus status) {
        return transactionHistoryRepository.findByUserAndStatusOrderByTransactionDateDesc(user, status);
    }

    public List<TransactionHistory> findAll() {
        return transactionHistoryRepository.findAllByOrderByTransactionDateDesc();
    }

    public void delete(Long id) {
        transactionHistoryRepository.deleteById(id);
    }

    public TransactionHistory recordTransaction(User user, Invoice invoice, Double amount, 
                                               String paymentMethod, String promotionCode, 
                                               Double discountAmount, TransactionHistory.TransactionStatus status) {
        TransactionHistory history = TransactionHistory.builder()
                .user(user)
                .invoice(invoice)
                .amount(amount)
                .transactionDate(new Date())
                .paymentMethod(paymentMethod)
                .promotionCodeUsed(promotionCode)
                .discountAmount(discountAmount)
                .status(status)
                .description("Transaction for invoice " + (invoice != null ? invoice.getId() : "N/A"))
                .build();

        return save(history);
    }
}
