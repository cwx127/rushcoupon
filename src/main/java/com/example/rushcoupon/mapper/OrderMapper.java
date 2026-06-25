package com.example.rushcoupon.mapper;

import com.example.rushcoupon.entity.Order;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface OrderMapper {

    @Insert("INSERT INTO `order` (user_id, coupon_id, status, expire_time) VALUES (#{userId}, #{couponId}, #{status}, #{expireTime})")
    void insert(Order order);

    @Select("SELECT * FROM `order` WHERE expire_time < #{now} AND status = #{status}")
    List<Order> selectTimeoutOrders(LocalDateTime now, Integer status);

    @Update("UPDATE `order` SET status = #{status} WHERE id = #{id}")
    void updateStatus(Long id, Integer status);

}