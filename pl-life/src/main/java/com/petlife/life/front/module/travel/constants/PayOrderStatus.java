package com.petlife.life.front.module.travel.constants;

public interface PayOrderStatus {
    Integer PENDING = 0; // 待支付
    Integer PAID = 1; // 已支付
    Integer CANCELLED = 2; // 已取消
    Integer REFUNDED = 3; // 已退款
}
