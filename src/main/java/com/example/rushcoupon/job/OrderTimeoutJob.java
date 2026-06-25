package com.example.rushcoupon.job;

import com.example.rushcoupon.entity.Order;
import com.example.rushcoupon.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class OrderTimeoutJob {

    private final OrderMapper orderMapper;
    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 每 30 秒执行一次，扫描超时未支付的订单
     */
    @Scheduled(fixedRate = 30000)
    public void cancelTimeoutOrders() {
        // 查询超时未支付的订单（status = 0 表示未支付）
        List<Order> timeoutOrders = orderMapper.selectTimeoutOrders(
                LocalDateTime.now(), 0
        );

        for (Order order : timeoutOrders) {
            // 1. 取消订单（status = 2 表示已取消）
            orderMapper.updateStatus(order.getId(), 2);

            // 2. 恢复 Redis 库存
            String stockKey = "coupon:stock:" + order.getCouponId();
            stringRedisTemplate.opsForValue().increment(stockKey);
        }

        if (!timeoutOrders.isEmpty()) {
            System.out.println("取消了 " + timeoutOrders.size() + " 个超时订单");
        }
    }
}