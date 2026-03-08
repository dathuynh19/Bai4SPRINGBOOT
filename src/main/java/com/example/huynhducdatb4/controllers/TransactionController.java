package com.example.huynhducdatb4.controllers;

import com.example.huynhducdatb4.entities.TransactionHistory;
import com.example.huynhducdatb4.entities.User;
import com.example.huynhducdatb4.services.TransactionHistoryService;
import com.example.huynhducdatb4.services.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Slf4j
@Controller
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionController {
    private final TransactionHistoryService transactionHistoryService;
    private final UserService userService;

    @GetMapping("/history")
    public String viewTransactionHistory(Authentication authentication, Model model) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        // Get current user - handle both OAuth and form login
        Optional<User> userOptional = Optional.empty();
        
        // For OAuth users, extract email from principal
        Object principal = authentication.getPrincipal();
        if (principal instanceof org.springframework.security.oauth2.core.user.OAuth2User) {
            String email = ((org.springframework.security.oauth2.core.user.OAuth2User) principal).getAttribute("email");
            userOptional = userService.findByEmail(email);
        } else {
            // For form login users, use the username
            String username = authentication.getName();
            userOptional = userService.findByUsername(username);
        }

        if (userOptional.isPresent()) {
            User user = userOptional.get();
            List<TransactionHistory> transactions = transactionHistoryService.findByUser(user);
            
            model.addAttribute("transactions", transactions);
            model.addAttribute("totalTransactions", transactions.size());
            
            // Calculate total amount
            Double totalAmount = transactions.stream()
                    .mapToDouble(t -> t.getAmount() != null ? t.getAmount() : 0)
                    .sum();
            model.addAttribute("totalAmount", totalAmount);
            
            // Count by status
            long completedCount = transactions.stream()
                    .filter(t -> t.getStatus() == TransactionHistory.TransactionStatus.COMPLETED)
                    .count();
            long pendingCount = transactions.stream()
                    .filter(t -> t.getStatus() == TransactionHistory.TransactionStatus.PENDING)
                    .count();
            long failedCount = transactions.stream()
                    .filter(t -> t.getStatus() == TransactionHistory.TransactionStatus.FAILED)
                    .count();
            long refundedCount = transactions.stream()
                    .filter(t -> t.getStatus() == TransactionHistory.TransactionStatus.REFUNDED)
                    .count();
            
            model.addAttribute("completedCount", completedCount);
            model.addAttribute("pendingCount", pendingCount);
            model.addAttribute("failedCount", failedCount);
            model.addAttribute("refundedCount", refundedCount);
            
            return "transaction/history";
        }

        return "redirect:/login";
    }

    @GetMapping("/history/detail/{id}")
    public String viewTransactionDetail(@PathVariable Long id, Authentication authentication, Model model) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        Optional<TransactionHistory> transaction = transactionHistoryService.findById(id);
        
        if (transaction.isPresent()) {
            TransactionHistory trans = transaction.get();
            
            // Get current user - handle both OAuth and form login
            Optional<User> userOptional = Optional.empty();
            
            // For OAuth users, extract email from principal
            Object principal = authentication.getPrincipal();
            if (principal instanceof org.springframework.security.oauth2.core.user.OAuth2User) {
                String email = ((org.springframework.security.oauth2.core.user.OAuth2User) principal).getAttribute("email");
                userOptional = userService.findByEmail(email);
            } else {
                // For form login users, use the username
                String username = authentication.getName();
                userOptional = userService.findByUsername(username);
            }
            
            // Check if the transaction belongs to the current user
            if (userOptional.isPresent() && trans.getUser() != null && 
                trans.getUser().getId().equals(userOptional.get().getId())) {
                model.addAttribute("transaction", trans);
                return "transaction/detail";
            }
        }

        return "redirect:/transactions/history";
    }

    @GetMapping("/history/filter")
    public String filterTransactions(
            @RequestParam(required = false) String status,
            Authentication authentication,
            Model model) {
        
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        // Get current user - handle both OAuth and form login
        Optional<User> userOptional = Optional.empty();
        
        // For OAuth users, extract email from principal
        Object principal = authentication.getPrincipal();
        if (principal instanceof org.springframework.security.oauth2.core.user.OAuth2User) {
            String email = ((org.springframework.security.oauth2.core.user.OAuth2User) principal).getAttribute("email");
            userOptional = userService.findByEmail(email);
        } else {
            // For form login users, use the username
            String username = authentication.getName();
            userOptional = userService.findByUsername(username);
        }

        if (userOptional.isPresent()) {
            User user = userOptional.get();
            List<TransactionHistory> transactions;

            if (status != null && !status.isEmpty()) {
                try {
                    TransactionHistory.TransactionStatus statusEnum = 
                            TransactionHistory.TransactionStatus.valueOf(status.toUpperCase());
                    transactions = transactionHistoryService.findByUserAndStatus(user, statusEnum);
                    model.addAttribute("filterStatus", status);
                } catch (IllegalArgumentException e) {
                    transactions = transactionHistoryService.findByUser(user);
                }
            } else {
                transactions = transactionHistoryService.findByUser(user);
            }

            model.addAttribute("transactions", transactions);
            model.addAttribute("totalTransactions", transactions.size());
            
            return "transaction/history";
        }

        return "redirect:/login";
    }

    @GetMapping("/admin")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String adminViewAllTransactions(Model model) {
        try {
            log.info("Admin accessing all transactions");
            List<TransactionHistory> allTransactions = transactionHistoryService.findAll();
            
            model.addAttribute("transactions", allTransactions);
            model.addAttribute("totalTransactions", allTransactions.size());
            
            // Calculate statistics
            double totalAmount = allTransactions.stream()
                    .mapToDouble(t -> t.getAmount() != null ? t.getAmount() : 0.0)
                    .sum();
            double totalDiscount = allTransactions.stream()
                    .mapToDouble(t -> t.getDiscountAmount() != null ? t.getDiscountAmount() : 0.0)
                    .sum();
            
            long completedTransactions = allTransactions.stream()
                    .filter(t -> t.getStatus() == TransactionHistory.TransactionStatus.COMPLETED)
                    .count();
            
            long pendingTransactions = allTransactions.stream()
                    .filter(t -> t.getStatus() == TransactionHistory.TransactionStatus.PENDING)
                    .count();
            
            long failedTransactions = allTransactions.stream()
                    .filter(t -> t.getStatus() == TransactionHistory.TransactionStatus.FAILED)
                    .count();
            
            model.addAttribute("totalAmount", totalAmount);
            model.addAttribute("totalDiscount", totalDiscount);
            model.addAttribute("completedCount", completedTransactions);
            model.addAttribute("pendingCount", pendingTransactions);
            model.addAttribute("failedCount", failedTransactions);
            
            return "transaction/admin-list";
        } catch (Exception e) {
            log.error("Error accessing admin transactions", e);
            model.addAttribute("error", "Lỗi khi tải danh sách giao dịch: " + e.getMessage());
            return "error/500";
        }
    }

    @GetMapping("/admin/detail/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String adminViewTransactionDetail(@PathVariable Long id, Model model) {
        try {
            log.info("Admin accessing transaction detail: id={}", id);
            Optional<TransactionHistory> transaction = transactionHistoryService.findById(id);
            
            if (transaction.isPresent()) {
                model.addAttribute("transaction", transaction.get());
                return "transaction/admin-detail";
            } else {
                model.addAttribute("error", "Không tìm thấy giao dịch!");
                return "redirect:/transactions/admin";
            }
        } catch (Exception e) {
            log.error("Error accessing transaction detail: id={}", id, e);
            model.addAttribute("error", "Lỗi khi tải chi tiết giao dịch: " + e.getMessage());
            return "error/500";
        }
    }
}
