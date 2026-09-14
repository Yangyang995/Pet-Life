package com.petlife.life.front.module.user.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CouponVO {
    private Long couponId; // 优惠券ID
    private String title; // 优惠券标题
    private BigDecimal discountValue; // 可抵扣金额
    private BigDecimal minAmount; // 最小使用金额
}