package com.petlife.life.front.module.user.enums;


public enum OrderStatusEnum1 {
    PENDING_CONFIRM(0, "待确认"),
    PENDING_PAY(1, "待支付"),
    IN_PROGRESS(2, "进行中"),
    PAID(3, "已完成"),
    COMPLETED(4, "已取消"),
    CANCELED(5, "已退款");

    private final Integer code;
    private final String desc;

    OrderStatusEnum1(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 根据状态码获取描述
    public static String getDescByCode(Integer code) {
        for (OrderStatusEnum1 status : values()) {
            if (status.code.equals(code)) {
                return status.desc;
            }
        }
        return "未知状态";
    }
}