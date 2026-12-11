package com.cinebook.controller;

import com.cinebook.dto.Dtos.*;
import com.cinebook.entity.Coupon;
import com.cinebook.service.CouponService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    @GetMapping
    public List<Coupon> list() {
        return couponService.listActive();
    }

    @PostMapping("/validate")
    public CouponValidateResponse validate(@Valid @RequestBody CouponValidateRequest req) {
        return couponService.validate(req.code(), req.amount());
    }
}
