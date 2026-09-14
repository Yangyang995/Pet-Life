package com.petlife.life.front.module.shop.module_market.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.shop.module_market.enums.CouponTypeEnum;
import com.petlife.life.front.module.shop.module_market.enums.DiscountTypeEnum;
import com.petlife.life.front.module.shop.module_product.enums.StatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;
import java.time.LocalDateTime;
/**
 * <p>
 * CouponsEntity  商品优惠券实体类
 * </p>
 *
 * @author han
 * @since 2025/11/14
 */
@Data
@TableName("t_shop_coupons")
@Accessors(chain = true)
public class ShopCouponsEntity {

    @Schema(description = "优惠券id")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "优惠券编号(一般用于兑换)")
    private String couponSn;

    @Schema(description = "优惠券名称")
    private String couponName;

    @Schema(description = "优惠券类型(1-平台优惠券/2-店铺优惠券)")
    private CouponTypeEnum couponType;

    @Schema(description = "适用商铺id(平台优惠券默认为0)")
    private Long usedToShop;

    @Schema(description = "折扣类型(1-满减/2-折扣)")
    private DiscountTypeEnum discountType;

    @Schema(description = "满减金额/折扣比列")
    private Double discount;

    @Schema(description = "优惠券最低使用金额")
    private Double minAmount;

    @Schema(description = "用户限领数量")
    private Integer perLimit;

    @Schema(description = "优惠券发行总数量")
    private Long totalCount;

    @Schema(description = "优惠券已使用数量")
    private Long usedCount;

    @Schema(description = "优惠券已领取数量")
    private Long receiveCount;

    @Schema(description = "优惠券描述")
    private String description;

    @Schema(description = "优惠券生效时间")
    private LocalDateTime startTime;

    @Schema(description = "优惠券失效时间")
    private LocalDateTime endTime;

    @Schema(description = "生效天数")
    private Integer validDays;

    @Schema(description = "适用商品类型(包涵大类和小类)")
    private Long usedToProductType;

    @Schema(description = "状态(0-禁用/1-启用)")
    private StatusEnum status;

    @Schema(description = "删除标志(0-未删除/1-已删除)")
    private Integer isDeleted;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    @Schema(description = "删除时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deletedTime;

}
