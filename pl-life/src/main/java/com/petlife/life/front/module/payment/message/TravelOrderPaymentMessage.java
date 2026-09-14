package com.petlife.life.front.module.payment.message;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 旅游订单支付请求（投递到 MQ，由支付消费者幂等落库）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TravelOrderPaymentMessage implements Serializable {

    private String orderNo;
    private Long userId;
    /** 实付金额，空则按订单总金额 */
    private BigDecimal actualAmount;
    private long submitTimeMillis;
}
