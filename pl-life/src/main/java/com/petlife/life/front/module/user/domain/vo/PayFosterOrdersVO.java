package com.petlife.life.front.module.user.domain.vo;

import lombok.Data;

@Data
public class PayFosterOrdersVO {
    private Long orderNo; // 订单订单
    private Long couponId; // 优惠券ID（null则不使用）
}
