package com.petlife.life.front.module.shop.module_market.domain.form;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.shop.module_market.enums.CouponTypeEnum;
import com.petlife.life.front.module.shop.module_market.enums.DiscountTypeEnum;
import com.petlife.life.front.module.shop.module_product.enums.StatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * ShopCouponUpdateForm
 * </p>
 * 优惠券更新表单
 * @author han
 * @Date 2026/4/13 14:55
 */
@Data
public class ShopCouponUpdateForm {

    @Schema(description = "优惠券id")
    @NotBlank(message = "优惠券id不能为空")
    private String id;

    @Schema(description = "优惠券名称")
    private String couponName;

    @Schema(description = "折扣类型(1-满减/2-折扣)")
    private DiscountTypeEnum discountType;

    @Schema(description = "满减金额/折扣比列")
    private Double discount;

    @Schema(description = "优惠券最低使用金额")
    private Double minAmount;

    @Schema(description = "用户限领数量")
    private Integer perLimit;

    @Schema(description = "添加优惠券数量(总量的更新只能添加不能减少)")
    private Long addCount;

    @Schema(description = "优惠券描述")
    private String description;

    @Schema(description = "优惠券生效时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @Schema(description = "优惠券失效时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    @Schema(description = "优惠券生效天数")
    private Integer validDays;

    @Schema(description = "适用商品类型id(可指定父类id或子类id)")
    private Long usedToProductType;

}
