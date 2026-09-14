package com.petlife.life.front.module.user.domain.Form;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class FosterCouponForm {
    /**
     * 秒杀券标题
     */
    private String title;

    /**
     * 使用规则
     */
    private String rules;

    /**
     * 优惠金额
     */
    private BigDecimal discountValue;

    /**
     * 库存
     */
    private Integer stock;

    /**
     * 生效时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime beginTime;

    /**
     * 失效时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime endTime;

    /**
     * 最小使用金额
     */
    private BigDecimal minAmount;

    /**
     * 抢购开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime seckillStartTime;

    /**
     * 抢购结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime seckillEndTime;

}
