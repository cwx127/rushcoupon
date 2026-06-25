package com.example.rushcoupon.service;

import com.example.rushcoupon.entity.Order;
import com.example.rushcoupon.mapper.OrderMapper;
import com.example.rushcoupon.util.RateLimitUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.core.io.ClassPathResource;
import java.time.LocalDateTime;
import java.util.Collections;
import org.springframework.dao.DuplicateKeyException;

@Service
@RequiredArgsConstructor
public class SeckillService {

    private final StringRedisTemplate stringRedisTemplate;
    private final OrderMapper orderMapper;
    private final RateLimitUtil rateLimitUtil;

    // 加载 Lua 脚本
    private static final DefaultRedisScript<Long> STOCK_DEDUCT_SCRIPT;
    static {
        STOCK_DEDUCT_SCRIPT = new DefaultRedisScript<>();
        STOCK_DEDUCT_SCRIPT.setLocation(new ClassPathResource("scripts/stock_deduct.lua"));
        STOCK_DEDUCT_SCRIPT.setResultType(Long.class);
    }

    // 初始化库存到 Redis
    public void initStock(Long couponId, int stock) {
        String key = "coupon:stock:" + couponId;
        stringRedisTemplate.opsForValue().set(key, String.valueOf(stock));
    }

    // 执行秒杀
    public boolean seckill(Long userId, Long couponId) {
        // 1. 限流检查
        if (!rateLimitUtil.tryAcquire(couponId)) {
            return false;
        }

        String stockKey = "coupon:stock:" + couponId;

        // 2. 执行 Lua 脚本扣减库存（原子操作）
        Long result = stringRedisTemplate.execute(
                STOCK_DEDUCT_SCRIPT,
                Collections.singletonList(stockKey)
        );

        // result = 0 库存不足，-1 库存不存在
        if (result == null || result <= 0) {
            return false;
        }

        // 3. 创建订单
        try {
            Order order = new Order();
            order.setUserId(userId);
            order.setCouponId(couponId);
            order.setStatus(0);
            order.setExpireTime(LocalDateTime.now().plusMinutes(15));
            orderMapper.insert(order);
            return true;
        } catch (Exception e) {
            // 唯一键冲突等异常，返回失败
            return false;
        }


    }
}