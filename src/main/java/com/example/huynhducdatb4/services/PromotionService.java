package com.example.huynhducdatb4.services;

import com.example.huynhducdatb4.entities.Promotion;
import com.example.huynhducdatb4.repositories.IPromotionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class PromotionService {
    private final IPromotionRepository promotionRepository;

    public Optional<Promotion> findByCode(String code) {
        return promotionRepository.findByCode(code.toUpperCase());
    }

    public List<Promotion> findAllActive() {
        return promotionRepository.findAllByIsActiveTrue();
    }

    public List<Promotion> findAll() {
        return promotionRepository.findAll();
    }

    public Promotion save(Promotion promotion) {
        // Đảm bảo mã luôn viết hoa
        if (promotion.getCode() != null) {
            promotion.setCode(promotion.getCode().toUpperCase());
        }
        
        // Kiểm tra mã trùng lặp nếu là tạo mới
        if (promotion.getId() == null) {
            Optional<Promotion> existingPromotion = findByCode(promotion.getCode());
            if (existingPromotion.isPresent()) {
                throw new IllegalArgumentException("Mã khuyến mãi '" + promotion.getCode() + "' đã tồn tại!");
            }
        }
        
        return promotionRepository.save(promotion);
    }

    public Optional<Promotion> findById(Long id) {
        return promotionRepository.findById(id);
    }

    public void delete(Long id) {
        promotionRepository.deleteById(id);
    }

    public double calculateDiscount(Promotion promotion, double totalAmount) {
        if (!promotion.isValid()) {
            return 0;
        }

        if (totalAmount < promotion.getMinOrderAmount()) {
            return 0;
        }

        if (promotion.getDiscountType() == Promotion.DiscountType.PERCENTAGE) {
            return totalAmount * (promotion.getDiscountValue() / 100);
        } else {
            return Math.min(promotion.getDiscountValue(), totalAmount);
        }
    }

    public void usePromotion(Promotion promotion) {
        if (promotion.getCurrentUses() == null) {
            promotion.setCurrentUses(0);
        }
        
        // Kiểm tra xem có vượt quá giới hạn không
        if (promotion.getMaxUses() != null && promotion.getCurrentUses() >= promotion.getMaxUses()) {
            throw new IllegalStateException("Mã khuyến mãi đã hết lượt sử dụng!");
        }
        
        promotion.setCurrentUses(promotion.getCurrentUses() + 1);
        promotionRepository.save(promotion);
    }

    public boolean isPromotionValid(Promotion promotion, double totalAmount) {
        return promotion.isValid() && totalAmount >= promotion.getMinOrderAmount();
    }

    public long getActivePromotionCount() {
        return promotionRepository.findAllByIsActiveTrue().size();
    }

    public long getTotalPromotionCount() {
        return promotionRepository.count();
    }
}
