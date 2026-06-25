package com.example.rushcoupon.service;

import com.example.rushcoupon.entity.Coupon;
import com.example.rushcoupon.entity.Order;
import com.example.rushcoupon.mapper.CouponMapper;
import com.example.rushcoupon.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponMapper couponMapper;
    private final OrderMapper orderMapper;
    private final StringRedisTemplate redisTemplate;

    public List<Coupon> getAvailableCoupons() {
        return couponMapper.selectAvailableCoupons();
    }

    // 在 CouponService.java 中添加
    public Coupon getCouponById(Long id) {
        return couponMapper.selectById(id);
    }

    @Transactional
    public boolean rushCoupon(Long userId, Long couponId) {
        String lockKey = "coupon:lock:" + couponId;
        try {
            Boolean locked = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", 5, java.util.concurrent.TimeUnit.SECONDS);
            if (locked == null || !locked) {
                return false;
            }

            Coupon coupon = couponMapper.selectById(couponId);
            if (coupon == null || coupon.getStatus() != 1) {
                return false;
            }
            if (coupon.getRemainStock() <= 0) {
                return false;
            }
            LocalDateTime now = LocalDateTime.now();
            if (now.isBefore(coupon.getStartTime()) || now.isAfter(coupon.getEndTime())) {
                return false;
            }

            Order order = new Order();
            order.setUserId(userId);
            order.setCouponId(couponId);
            order.setStatus(0);
            order.setExpireTime(now.plusMinutes(15));

            try {
                orderMapper.insert(order);
            } catch (Exception e) {
                return false;
            }

            return true;
        } finally {
            redisTemplate.delete(lockKey);
        }
    }
}
