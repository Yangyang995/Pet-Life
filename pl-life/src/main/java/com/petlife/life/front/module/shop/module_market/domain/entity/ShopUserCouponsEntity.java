package com.petlife.life.front.module.shop.module_market.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.user.enums.couponStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;
import java.time.LocalDateTime;

/**
 * <p>
 * ShopUserCouponsEntity
 * </p>
 *
 * @author han
 * @Date 2026/4/15 19:41
 */
@Data
@TableName("t_shop_user_coupons")
@Accessors(chain = true)
public class ShopUserCouponsEntity {

    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "用户商品优惠券id")
    private Long id;

    @Schema(description = "用户id")
    private Long userId;

    @Schema(description = "优惠券id")
    private Long couponId;

    @Schema(description = "优惠券状态(0:未使用,1:已使用,2:已过期)")
    private couponStatusEnum status;

    @Schema(description = "优惠券领取时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime receiveTime;

    @Schema(description = "优惠券过期时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime expireTime;

    @Schema(description = "优惠券使用时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime usedTime;

    @Schema(description = "使用优惠券的订单id")
    private Long orderId;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;

    @Schema(description = "删除状态(0:未删除,1:已删除)")
    private Integer isDeleted;

    @Schema(description = "删除时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime deletedTime;

}
