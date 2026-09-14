package com.petlife.life.front.module.user.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.petlife.life.front.module.user.enums.couponStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户优惠券关联实体类
 */
@Data
@TableName("user_coupons")
public class UserCoupons {
    /**
     * 用户优惠券ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 优惠券ID
     */
    private Long couponsId;

    /**
     * 优惠券类型：1-宠物商品型 2-宠物服务型
     */
    private Integer couponsType;

    /**
     * 状态：0-未使用 1-已使用 2-已过期
     */
    private couponStatusEnum status;

    /**
     * 优惠券使用时间
     */
    private LocalDateTime usedTime;
}