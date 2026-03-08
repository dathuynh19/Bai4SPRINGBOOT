package com.example.huynhducdatb4.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.hibernate.Hibernate;

import java.util.Date;
import java.util.Objects;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "promotions")
public class Promotion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "code", unique = true, nullable = false)
    @NotBlank(message = "Promotion code is required")
    private String code;

    @Column(name = "description")
    private String description;

    @Column(name = "discount_type")
    @Enumerated(EnumType.STRING)
    private DiscountType discountType; // PERCENTAGE or FIXED_AMOUNT

    @Column(name = "discount_value")
    @Min(0)
    private Double discountValue;

    @Column(name = "min_order_amount")
    @Min(0)
    @Builder.Default
    private Double minOrderAmount = 0.0;

    @Column(name = "max_uses")
    @Min(0)
    private Integer maxUses;

    @Column(name = "current_uses")
    @Min(0)
    @Builder.Default
    private Integer currentUses = 0;

    @Column(name = "start_date")
    private Date startDate;

    @Column(name = "end_date")
    private Date endDate;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    public enum DiscountType {
        PERCENTAGE, FIXED_AMOUNT
    }

    public boolean isValid() {
        Date now = new Date();
        return isActive &&
                (startDate == null || startDate.before(now)) &&
                (endDate == null || endDate.after(now)) &&
                (maxUses == null || currentUses < maxUses);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        Promotion promotion = (Promotion) o;
        return getId() != null && Objects.equals(getId(), promotion.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
