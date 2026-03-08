package com.example.huynhducdatb4.services;

import com.example.huynhducdatb4.daos.Cart;
import com.example.huynhducdatb4.daos.Item;
import com.example.huynhducdatb4.entities.Invoice;
import com.example.huynhducdatb4.entities.ItemInvoice;
import com.example.huynhducdatb4.entities.Promotion;
import com.example.huynhducdatb4.repositories.IBookRepository;
import com.example.huynhducdatb4.repositories.IInvoiceRepository;
import com.example.huynhducdatb4.repositories.IItemInvoiceRepository;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(isolation = Isolation.SERIALIZABLE, rollbackFor = {Exception.class, Throwable.class})
public class CartService {
    private static final String CART_SESSION_KEY = "cart";
    private static final String PROMOTION_SESSION_KEY = "promotion";
    private final IInvoiceRepository invoiceRepository;
    private final IItemInvoiceRepository itemInvoiceRepository;
    private final IBookRepository bookRepository;
    private final PromotionService promotionService;

    public Cart getCart(@NotNull HttpSession session) {
        return Optional.ofNullable((Cart) session.getAttribute(CART_SESSION_KEY)).orElseGet(() -> {
            Cart cart = new Cart();
            session.setAttribute(CART_SESSION_KEY, cart);
            return cart;
        });
    }

    public void updateCart(@NotNull HttpSession session, Cart cart) {
        session.setAttribute(CART_SESSION_KEY, cart);
    }

    public void removeCart(@NotNull HttpSession session) {
        session.removeAttribute(CART_SESSION_KEY);
    }

    public int getSumQuantity(@NotNull HttpSession session) {
        return getCart(session).getCartItems().stream().mapToInt(Item::getQuantity).sum();
    }

    public double getSumPrice(@NotNull HttpSession session) {
        return getCart(session).getCartItems().stream().mapToDouble(item -> item.getPrice() * item.getQuantity()).sum();
    }

    public void applyPromotion(@NotNull HttpSession session, String promotionCode) {
        Optional<Promotion> promotion = promotionService.findByCode(promotionCode);
        if (promotion.isPresent() && promotion.get().isValid()) {
            double totalPrice = getSumPrice(session);
            if (totalPrice >= promotion.get().getMinOrderAmount()) {
                session.setAttribute(PROMOTION_SESSION_KEY, promotion.get());
            } else {
                session.removeAttribute(PROMOTION_SESSION_KEY);
            }
        } else {
            session.removeAttribute(PROMOTION_SESSION_KEY);
        }
    }

    public void removePromotion(@NotNull HttpSession session) {
        session.removeAttribute(PROMOTION_SESSION_KEY);
    }

    public Optional<Promotion> getAppliedPromotion(@NotNull HttpSession session) {
        return Optional.ofNullable((Promotion) session.getAttribute(PROMOTION_SESSION_KEY));
    }

    public double getDiscountAmount(@NotNull HttpSession session) {
        Optional<Promotion> promotion = getAppliedPromotion(session);
        if (promotion.isPresent()) {
            double totalPrice = getSumPrice(session);
            return promotionService.calculateDiscount(promotion.get(), totalPrice);
        }
        return 0;
    }

    public double getFinalPrice(@NotNull HttpSession session) {
        double totalPrice = getSumPrice(session);
        double discount = getDiscountAmount(session);
        return Math.max(0, totalPrice - discount);
    }

    public void saveCart(@NotNull HttpSession session) {
        var cart = getCart(session);
        if (cart.getCartItems().isEmpty()) return;
        
        var invoice = new Invoice();
        invoice.setInvoiceDate(new Date(new Date().getTime()));
        double finalPrice = getFinalPrice(session);
        invoice.setPrice(finalPrice);
        invoiceRepository.save(invoice);
        
        cart.getCartItems().forEach(item -> {
            var itemInvoice = new ItemInvoice();
            itemInvoice.setInvoice(invoice);
            itemInvoice.setQuantity(item.getQuantity());
            itemInvoice.setBook(bookRepository.findById(item.getBookId()).orElseThrow());
            itemInvoiceRepository.save(itemInvoice);
        });

        // Mark promotion as used
        Optional<Promotion> appliedPromotion = getAppliedPromotion(session);
        if (appliedPromotion.isPresent()) {
            promotionService.usePromotion(appliedPromotion.get());
        }

        removeCart(session);
        removePromotion(session);
    }
}

