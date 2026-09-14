package com.petlife.life.front.module.user.domain.entity;

import com.petlife.life.front.module.user.enums.couponStatusEnum;
import lombok.Data;

@Data
public class SeckillMessage {
    private Long userId;       // 用户ID
    private Long couponId;     // 优惠券ID
}