package com.example.rushcoupon.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Coupon {
    private Long id;
    private String name;
    private Integer totalStock;
    private Integer remainStock;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}