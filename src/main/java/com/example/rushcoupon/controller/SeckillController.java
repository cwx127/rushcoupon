package com.example.rushcoupon.controller;

import com.example.rushcoupon.service.SeckillService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/seckill")
@RequiredArgsConstructor
public class SeckillController {

    private final SeckillService seckillService;

    @PostMapping("/grab")
    public ResponseEntity<Map<String, Object>> grab(
            @RequestParam Long userId,
            @RequestParam Long couponId) {

        boolean success = seckillService.seckill(userId, couponId);
        Map<String, Object> result = new HashMap<>();

        if (success) {
            result.put("code", 200);
            result.put("message", "抢券成功！");
        } else {
            result.put("code", 400);
            result.put("message", "抢券失败，库存不足或已抢过");
        }

        return ResponseEntity.ok(result);
    }
}