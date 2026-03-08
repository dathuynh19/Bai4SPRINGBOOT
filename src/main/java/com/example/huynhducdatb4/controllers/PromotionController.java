package com.example.huynhducdatb4.controllers;

import com.example.huynhducdatb4.entities.Promotion;
import com.example.huynhducdatb4.services.PromotionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Slf4j
@Controller
@RequestMapping("/promotions")
@RequiredArgsConstructor
public class PromotionController {
    private final PromotionService promotionService;

    // User endpoints - view promotions
    @GetMapping
    public String listPromotions(Model model) {
        List<Promotion> promotions = promotionService.findAllActive();
        model.addAttribute("promotions", promotions);
        return "promotion/list";
    }

    @GetMapping("/{id}")
    public String viewPromotion(@PathVariable Long id, Model model) {
        Optional<Promotion> promotion = promotionService.findById(id);
        if (promotion.isPresent()) {
            model.addAttribute("promotion", promotion.get());
            return "promotion/detail";
        }
        return "redirect:/promotions";
    }

    // Admin endpoints - manage promotions
    @GetMapping("/admin/list")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String adminListPromotions(Model model) {
        List<Promotion> promotions = promotionService.findAll();
        model.addAttribute("promotions", promotions);
        long activeCount = promotions.stream().filter(p -> Boolean.TRUE.equals(p.getIsActive())).count();
        long inactiveCount = promotions.size() - activeCount;
        model.addAttribute("activeCount", activeCount);
        model.addAttribute("inactiveCount", inactiveCount);
        return "promotion/admin-list";
    }

    @GetMapping("/admin/create")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String showCreateForm(Model model) {
        model.addAttribute("promotion", new Promotion());
        model.addAttribute("discountTypes", Promotion.DiscountType.values());
        return "promotion/create";
    }

    @PostMapping("/admin/save")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String savePromotion(@RequestParam String code,
                               @RequestParam String description,
                               @RequestParam String discountType,
                               @RequestParam Double discountValue,
                               @RequestParam(required = false) Double minOrderAmount,
                               @RequestParam(required = false) Integer maxUses,
                               @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
                               @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate,
                               @RequestParam(required = false) Boolean isActive,
                               RedirectAttributes redirectAttributes) {
        try {
            log.info("Creating new promotion: code={}, description={}, discountType={}, discountValue={}", 
                    code, description, discountType, discountValue);
            
            // Kiểm tra mã trùng lặp
            if (promotionService.findByCode(code).isPresent()) {
                log.warn("Promotion code already exists: {}", code);
                redirectAttributes.addFlashAttribute("error", "Mã khuyến mãi '" + code.toUpperCase() + "' đã tồn tại!");
                return "redirect:/promotions/admin/create";
            }

            Promotion promotion = Promotion.builder()
                    .code(code.toUpperCase())
                    .description(description)
                    .discountType(Promotion.DiscountType.valueOf(discountType))
                    .discountValue(discountValue)
                    .minOrderAmount(minOrderAmount != null ? minOrderAmount : 0.0)
                    .maxUses(maxUses)
                    .currentUses(0)
                    .startDate(startDate)
                    .endDate(endDate)
                    .isActive(isActive != null ? isActive : true)
                    .build();

            Promotion saved = promotionService.save(promotion);
            log.info("Promotion created successfully: id={}, code={}", saved.getId(), saved.getCode());
            redirectAttributes.addFlashAttribute("success", "Mã khuyến mãi đã được tạo thành công!");
            return "redirect:/promotions/admin/list";
        } catch (IllegalArgumentException e) {
            log.error("Illegal argument error: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/promotions/admin/create";
        } catch (Exception e) {
            log.error("Error creating promotion", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi khi tạo mã khuyến mãi: " + e.getMessage());
            return "redirect:/promotions/admin/create";
        }
    }

    @GetMapping("/admin/edit/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String showEditForm(@PathVariable Long id, Model model) {
        Optional<Promotion> promotion = promotionService.findById(id);
        if (promotion.isPresent()) {
            model.addAttribute("promotion", promotion.get());
            model.addAttribute("discountTypes", Promotion.DiscountType.values());
            return "promotion/edit";
        }
        return "redirect:/promotions/admin/list";
    }

    @PostMapping("/admin/update/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String updatePromotion(@PathVariable Long id,
                                 @RequestParam String code,
                                 @RequestParam String description,
                                 @RequestParam String discountType,
                                 @RequestParam Double discountValue,
                                 @RequestParam(required = false) Double minOrderAmount,
                                 @RequestParam(required = false) Integer maxUses,
                                 @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
                                 @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate,
                                 @RequestParam(required = false) Boolean isActive,
                                 RedirectAttributes redirectAttributes) {
        try {
            log.info("Updating promotion: id={}, code={}, discountType={}, discountValue={}", 
                    id, code, discountType, discountValue);
            
            Optional<Promotion> promotionOpt = promotionService.findById(id);
            if (promotionOpt.isPresent()) {
                Promotion promotion = promotionOpt.get();
                promotion.setCode(code.toUpperCase());
                promotion.setDescription(description);
                promotion.setDiscountType(Promotion.DiscountType.valueOf(discountType));
                promotion.setDiscountValue(discountValue);
                promotion.setMinOrderAmount(minOrderAmount != null ? minOrderAmount : 0.0);
                promotion.setMaxUses(maxUses);
                promotion.setStartDate(startDate);
                promotion.setEndDate(endDate);
                promotion.setIsActive(isActive != null ? isActive : true);

                promotionService.save(promotion);
                log.info("Promotion updated successfully: id={}", id);
                redirectAttributes.addFlashAttribute("success", "Mã khuyến mãi đã được cập nhật thành công!");
            } else {
                log.warn("Promotion not found: id={}", id);
                redirectAttributes.addFlashAttribute("error", "Không tìm thấy mã khuyến mãi!");
            }
            return "redirect:/promotions/admin/list";
        } catch (Exception e) {
            log.error("Error updating promotion: id={}", id, e);
            redirectAttributes.addFlashAttribute("error", "Lỗi khi cập nhật mã khuyến mãi: " + e.getMessage());
            return "redirect:/promotions/admin/edit/" + id;
        }
    }

    @PostMapping("/admin/delete/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String deletePromotion(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            promotionService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Mã khuyến mãi đã được xoá thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi khi xoá mã khuyến mãi: " + e.getMessage());
        }
        return "redirect:/promotions/admin/list";
    }

    @PostMapping("/admin/activate/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String activatePromotion(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Optional<Promotion> promotionOpt = promotionService.findById(id);
            if (promotionOpt.isPresent()) {
                Promotion promotion = promotionOpt.get();
                promotion.setIsActive(true);
                promotionService.save(promotion);
                redirectAttributes.addFlashAttribute("success", "Mã khuyến mãi đã được kích hoạt!");
            } else {
                redirectAttributes.addFlashAttribute("error", "Không tìm thấy mã khuyến mãi!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi khi kích hoạt mã khuyến mãi: " + e.getMessage());
        }
        return "redirect:/promotions/admin/list";
    }

    @PostMapping("/admin/deactivate/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String deactivatePromotion(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Optional<Promotion> promotionOpt = promotionService.findById(id);
            if (promotionOpt.isPresent()) {
                Promotion promotion = promotionOpt.get();
                promotion.setIsActive(false);
                promotionService.save(promotion);
                redirectAttributes.addFlashAttribute("success", "Mã khuyến mãi đã được vô hiệu hóa!");
            } else {
                redirectAttributes.addFlashAttribute("error", "Không tìm thấy mã khuyến mãi!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi khi vô hiệu hóa mã khuyến mãi: " + e.getMessage());
        }
        return "redirect:/promotions/admin/list";
    }
}
