package com.example.huynhducdatb4.controllers;

import com.example.huynhducdatb4.entities.Invoice;
import com.example.huynhducdatb4.entities.Payment;
import com.example.huynhducdatb4.entities.Promotion;
import com.example.huynhducdatb4.entities.User;
import com.example.huynhducdatb4.repositories.IInvoiceRepository;
import com.example.huynhducdatb4.repositories.IUserRepository;
import com.example.huynhducdatb4.services.CartService;
import com.example.huynhducdatb4.services.PaymentService;
import com.example.huynhducdatb4.services.PromotionService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;
    private final PromotionService promotionService;
    private final PaymentService paymentService;
    private final IUserRepository userRepository;
    private final IInvoiceRepository invoiceRepository;

    @GetMapping
    public String showCart(HttpSession session,
                           @NotNull Model model) {
        model.addAttribute("cart", cartService.getCart(session));
        model.addAttribute("totalPrice", cartService.getSumPrice(session));
        model.addAttribute("totalQuantity", cartService.getSumQuantity(session));
        model.addAttribute("discountAmount", cartService.getDiscountAmount(session));
        model.addAttribute("finalPrice", cartService.getFinalPrice(session));
        
        Optional<Promotion> appliedPromotion = cartService.getAppliedPromotion(session);
        if (appliedPromotion.isPresent()) {
            model.addAttribute("appliedPromotion", appliedPromotion.get());
        }
        
        return "book/cart";
    }

    @GetMapping("/removeFromCart/{id}")
    public String removeFromCart(HttpSession session,
                                 @PathVariable Long id) {
        var cart = cartService.getCart(session);
        cart.removeItems(id);
        return "redirect:/cart";
    }

    @GetMapping("/updateCart/{id}/{quantity}")
    public String updateCart(HttpSession session,
                             @PathVariable Long id,
                             @PathVariable int quantity) {
        var cart = cartService.getCart(session);
        cart.updateItems(id, quantity);
        // persist updated cart in session and redirect so totals are recalculated
        cartService.updateCart(session, cart);
        return "redirect:/cart";
    }

    @GetMapping("/checkout")
    public String checkout(HttpSession session, Model model) {
        var cart = cartService.getCart(session);
        model.addAttribute("cart", cart.getCartItems());
        model.addAttribute("totalPrice", cartService.getSumPrice(session));
        model.addAttribute("totalQuantity", cartService.getSumQuantity(session));
        model.addAttribute("discountAmount", cartService.getDiscountAmount(session));
        model.addAttribute("finalPrice", cartService.getFinalPrice(session));
        
        Optional<Promotion> appliedPromotion = cartService.getAppliedPromotion(session);
        if (appliedPromotion.isPresent()) {
            model.addAttribute("appliedPromotion", appliedPromotion.get());
        }
        
        return "book/checkout";
    }

    @GetMapping("/clearCart")
    public String clearCart(HttpSession session) {
        cartService.removeCart(session);
        return "redirect:/cart";
    }

    @PostMapping("/applyPromotion")
    public String applyPromotion(HttpSession session,
                                @RequestParam String promotionCode,
                                @NotNull Model model) {
        cartService.applyPromotion(session, promotionCode);
        return "redirect:/cart";
    }

    @GetMapping("/removePromotion")
    public String removePromotion(HttpSession session) {
        cartService.removePromotion(session);
        return "redirect:/cart";
    }

    @PostMapping("/payment")
    public String processPayment(HttpSession session,
                                @RequestParam(value = "paymentMethod", required = false) String paymentMethod,
                                @NotNull Model model) {
        var cart = cartService.getCart(session);
        if (cart.getCartItems().isEmpty()) {
            return "redirect:/cart";
        }

        // Get current user - handle both OAuth and form login
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Optional<User> user = Optional.empty();
        
        // For OAuth users, extract email from principal
        Object principal = authentication.getPrincipal();
        if (principal instanceof org.springframework.security.oauth2.core.user.OAuth2User) {
            String email = ((org.springframework.security.oauth2.core.user.OAuth2User) principal).getAttribute("email");
            user = userRepository.findByEmail(email);
        } else {
            // For form login users, use the username
            String currentUsername = authentication.getName();
            user = userRepository.findByUsername(currentUsername);
        }

        if (user.isEmpty()) {
            model.addAttribute("error", "User not found");
            return "redirect:/login";
        }

        // Create invoice
        double finalPrice = cartService.getFinalPrice(session);
        Invoice invoice = new Invoice();
        invoice.setUser(user.get());
        invoice.setPrice(finalPrice);
        Invoice savedInvoice = invoiceRepository.save(invoice);

        // Create payment
        Payment.PaymentMethod method = Payment.PaymentMethod.CREDIT_CARD;
        try {
            if (paymentMethod != null && !paymentMethod.isEmpty()) {
                method = Payment.PaymentMethod.valueOf(paymentMethod.toUpperCase());
            }
        } catch (IllegalArgumentException e) {
            method = Payment.PaymentMethod.CREDIT_CARD;
        }

        Payment payment = paymentService.createPayment(savedInvoice, user.get(), finalPrice, method);

        // Save cart items to invoice
        var cartItems = cart.getCartItems();
        cartService.saveCart(session);

        model.addAttribute("payment", payment);
        model.addAttribute("invoice", savedInvoice);
        return "book/payment-confirmation";
    }

    @PostMapping("/confirmPayment/{paymentId}")
    public String confirmPayment(@PathVariable Long paymentId,
                                @NotNull Model model) {
        Optional<Payment> paymentOpt = paymentService.findById(paymentId);
        if (paymentOpt.isPresent()) {
            Payment payment = paymentOpt.get();
            // Simulate payment processing
            boolean success = paymentService.processPaymentSimulation(payment);
            
            model.addAttribute("payment", payment);
            model.addAttribute("success", success);
            
            if (success) {
                return "book/payment-success";
            } else {
                return "book/payment-failed";
            }
        }
        model.addAttribute("error", "Payment not found");
        return "book/payment-failed";
    }

    @PostMapping("/processPayment")
    public String processCheckoutPayment(HttpSession session,
                                        @RequestParam String gtin,
                                        @RequestParam String address,
                                        @RequestParam String phone,
                                        @RequestParam(required = false) String note,
                                        @RequestParam String paymentMethod,
                                        @NotNull Model model) {
        var cart = cartService.getCart(session);
        if (cart.getCartItems().isEmpty()) {
            return "redirect:/cart";
        }

        // Get current user - handle both OAuth and form login
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Optional<User> user = Optional.empty();
        
        // For OAuth users, extract email from principal
        Object principal = authentication.getPrincipal();
        if (principal instanceof org.springframework.security.oauth2.core.user.OAuth2User) {
            String email = ((org.springframework.security.oauth2.core.user.OAuth2User) principal).getAttribute("email");
            user = userRepository.findByEmail(email);
        } else {
            // For form login users, use the username
            String currentUsername = authentication.getName();
            user = userRepository.findByUsername(currentUsername);
        }

        if (user.isEmpty()) {
            model.addAttribute("error", "User not found");
            return "redirect:/login";
        }

        // Create invoice with additional fields
        double finalPrice = cartService.getFinalPrice(session);
        Invoice invoice = new Invoice();
        invoice.setUser(user.get());
        invoice.setPrice(finalPrice);
        Invoice savedInvoice = invoiceRepository.save(invoice);

        // Create payment
        Payment.PaymentMethod method = Payment.PaymentMethod.CREDIT_CARD;
        try {
            if (paymentMethod != null && !paymentMethod.isEmpty()) {
                method = Payment.PaymentMethod.valueOf(paymentMethod.toUpperCase());
            }
        } catch (IllegalArgumentException e) {
            method = Payment.PaymentMethod.CREDIT_CARD;
        }

        Payment payment = paymentService.createPayment(savedInvoice, user.get(), finalPrice, method);

        // Store additional checkout info in session for later use
        session.setAttribute("checkoutGTIN", gtin);
        session.setAttribute("checkoutAddress", address);
        session.setAttribute("checkoutPhone", phone);
        session.setAttribute("checkoutNote", note);

        model.addAttribute("payment", payment);
        model.addAttribute("invoice", savedInvoice);
        model.addAttribute("checkoutData", Map.of(
            "gtin", gtin,
            "address", address,
            "phone", phone,
            "note", note != null ? note : ""
        ));
        
        return "book/payment-confirmation";
    }
}
