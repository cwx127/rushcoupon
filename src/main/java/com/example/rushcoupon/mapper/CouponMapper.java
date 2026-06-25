package com.example.rushcoupon.mapper;

import com.example.rushcoupon.entity.Coupon;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface CouponMapper {

    @Select("SELECT * FROM coupon WHERE status = 1 AND end_time > NOW()")
    List<Coupon> selectAvailableCoupons();

    @Select("SELECT * FROM coupon WHERE id = #{id}")
    Coupon selectById(Long id);
}