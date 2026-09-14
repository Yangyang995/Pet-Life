package com.petlife.life.front.module.user.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.petlife.life.front.module.user.enums.couponStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 寄养优惠券实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("foster_coupon")
public class FosterCoupon {
    /**
     * 主键
     */
    @TableId
    private Long id;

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
    private LocalDateTime beginTime;

    /**
     * 失效时间
     */
    private LocalDateTime endTime;

    /**
     * 最小使用金额
     */
    private BigDecimal minAmount;

    /**
     * 逻辑删除：0-未删除，1-已删除
     */
    private Integer isDeleted;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 抢购开始时间
     */
    private LocalDateTime seckillStartTime;

     /**
     * 抢购结束时间
     */
    private LocalDateTime seckillEndTime;
}