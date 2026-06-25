package com.example.rushcoupon.controller;

import com.example.rushcoupon.entity.Coupon;
import com.example.rushcoupon.service.CouponService;
import com.example.rushcoupon.service.SeckillService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/coupon")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;
    private final SeckillService seckillService;

    /**
     * 获取可用优惠券列表
     */
    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> getCouponList() {
        List<Coupon> coupons = couponService.getAvailableCoupons();
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", coupons);
        return ResponseEntity.ok(result);
    }

    /**
     * 初始化优惠券库存到 Redis（秒杀前调用）
     */
    @GetMapping("/init-stock/{couponId}")
    public ResponseEntity<Map<String, Object>> initStock(@PathVariable Long couponId) {
        Coupon coupon = couponService.getCouponById(couponId);
        Map<String, Object> result = new HashMap<>();

        if (coupon != null) {
            seckillService.initStock(couponId, coupon.getRemainStock());
            result.put("code", 200);
            result.put("message", "库存初始化成功，库存数量：" + coupon.getRemainStock());
        } else {
            result.put("code", 404);
            result.put("message", "优惠券不存在");
        }

        return ResponseEntity.ok(result);
    }

    /**
     * 直接抢购（使用 Redis 锁方式，作为对比）
     */
    @PostMapping("/rush")
    public ResponseEntity<Map<String, Object>> rushCoupon(
            @RequestParam Long userId,
            @RequestParam Long couponId) {

        boolean success = couponService.rushCoupon(userId, couponId);
        Map<String, Object> result = new HashMap<>();

        if (success) {
            result.put("code", 200);
            result.put("message", "抢购成功");
        } else {
            result.put("code", 400);
            result.put("message", "抢购失败");
        }

        return ResponseEntity.ok(result);
    }
}