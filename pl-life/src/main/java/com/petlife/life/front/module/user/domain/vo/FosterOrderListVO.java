package com.petlife.life.front.module.user.domain.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class FosterOrderListVO {
    // 订单基本信息
    private Long orderNo; // 订单编号
    private String orderStatusDesc; // 订单状态描述（如“已支付”）
    private LocalDateTime createTime; // 下单时间
    private String serviceName; // 基础服务名称
    private Integer totalDays; // 寄养天数
    private BigDecimal totalAmount; // 订单总金额
}