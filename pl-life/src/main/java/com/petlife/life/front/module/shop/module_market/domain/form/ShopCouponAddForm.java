package com.petlife.life.front.module.shop.module_market.domain.form;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.shop.module_market.enums.DiscountTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;
/**
 * <p>
 * ShopCouponAddForm
 * </p>
 * 优惠券添加表单
 * @author han
 * @Date 2026/4/13 14:45
 */
@Data
public class ShopCouponAddForm {

    @Schema(description = "优惠券名称")
    @NotBlank(message = "优惠券名称不能为空")
    private String couponName;

    @Schema(description = "折扣类型(1-满减/2-折扣)")
    @NotNull(message = "折扣类型不能为空")
    private DiscountTypeEnum discountType;

    @Schema(description = "满减金额/折扣比列")
    @NotNull(message = "满减金额/折扣比列不能为空")
    private Double discount;

    @Schema(description = "优惠券最低使用金额")
    private Double minAmount;

    @Schema(description = "用户限领数量")
    private Integer perLimit = 1;

    @Schema(description = "优惠券发行总数量")
    @NotNull(message = "优惠券发行总数量不能为空")
    @Min(value = 1, message = "优惠券发行总数量必须大于0")
    private Long totalCount;

    @Schema(description = "优惠券描述")
    private String description;

    @Schema(description = "优惠券生效时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @NotNull(message = "优惠券生效时间不能为空")
    private LocalDateTime startTime;

    @Schema(description = "优惠券失效时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @NotNull(message = "优惠券失效时间不能为空")
    private LocalDateTime endTime;

    @Schema(description = "生效天数")
    @NotNull(message = "生效天数不能为空")
    @Min(value = 1, message = "生效天数必须大于0")
    private Integer validDays;

    @Schema(description = "适用商品类型id(可指定父类id或子类id)/0-所有商品可用")
    private Long usedToProductType;

}
