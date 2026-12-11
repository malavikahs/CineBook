package com.cinebook.service;

import com.cinebook.dto.Dtos.*;
import com.cinebook.entity.Coupon;
import com.cinebook.exception.ApiException;
import com.cinebook.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;

    /** Public list: only active, not-expired coupons. */
    public List<Coupon> listActive() {
        LocalDate today = LocalDate.now();
        return couponRepository.findByActiveTrue().stream()
                .filter(c -> !c.getValidTill().isBefore(today)).toList();
    }

    public List<Coupon> listAll() {
        return couponRepository.findAll();
    }

    public CouponValidateResponse validate(String code, double amount) {
        Coupon c = couponRepository.findByCodeIgnoreCase(code.trim()).orElse(null);
        if (c == null || !c.isActive()) return new CouponValidateResponse(false, code, 0, "Invalid coupon code");
        if (c.getValidTill().isBefore(LocalDate.now())) return new CouponValidateResponse(false, code, 0, "This coupon has expired");
        if (amount < c.getMinAmount()) {
            return new CouponValidateResponse(false, code, 0, "Minimum order of Rs." + (int) c.getMinAmount() + " required");
        }
        double discount = amount * c.getDiscountPercent() / 100.0;
        if (c.getMaxDiscount() > 0) discount = Math.min(discount, c.getMaxDiscount());
        discount = Math.round(discount * 100.0) / 100.0;
        return new CouponValidateResponse(true, c.getCode(), discount, c.getDiscountPercent() + "% off applied");
    }

    @Transactional
    public Coupon create(CouponRequest r) {
        if (couponRepository.findByCodeIgnoreCase(r.code().trim()).isPresent()) {
            throw ApiException.conflict("Coupon code already exists");
        }
        return couponRepository.save(apply(new Coupon(), r));
    }

    @Transactional
    public Coupon update(Long id, CouponRequest r) {
        Coupon c = couponRepository.findById(id).orElseThrow(() -> ApiException.notFound("Coupon not found"));
        return couponRepository.save(apply(c, r));
    }

    @Transactional
    public void delete(Long id) {
        couponRepository.deleteById(id);
    }

    private Coupon apply(Coupon c, CouponRequest r) {
        c.setCode(r.code().trim().toUpperCase());
        c.setDescription(r.description());
        c.setDiscountPercent(r.discountPercent());
        c.setMaxDiscount(r.maxDiscount());
        c.setMinAmount(r.minAmount());
        c.setValidTill(r.validTill());
        c.setActive(r.active());
        return c;
    }
}
