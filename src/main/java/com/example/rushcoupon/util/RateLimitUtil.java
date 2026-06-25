package com.example.rushcoupon.util;

import com.google.common.util.concurrent.RateLimiter;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitUtil {

    // 每个优惠券一个限流器，每秒允许 100 个请求
    private ConcurrentHashMap<Long, RateLimiter> limiters = new ConcurrentHashMap<>();

    public boolean tryAcquire(Long couponId) {
        RateLimiter limiter = limiters.computeIfAbsent(
                couponId,
                k -> RateLimiter.create(100.0) // 每秒 100 个令牌
        );
        return limiter.tryAcquire();
    }
}