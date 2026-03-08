package com.example.huynhducdatb4.repositories;

import com.example.huynhducdatb4.entities.TransactionHistory;
import com.example.huynhducdatb4.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface ITransactionHistoryRepository extends JpaRepository<TransactionHistory, Long> {
    List<TransactionHistory> findByUserOrderByTransactionDateDesc(User user);
    
    List<TransactionHistory> findByUserAndTransactionDateBetweenOrderByTransactionDateDesc(
        User user, Date startDate, Date endDate);
    
    List<TransactionHistory> findByUserAndStatusOrderByTransactionDateDesc(
        User user, TransactionHistory.TransactionStatus status);
    
    List<TransactionHistory> findAllByOrderByTransactionDateDesc();
}
