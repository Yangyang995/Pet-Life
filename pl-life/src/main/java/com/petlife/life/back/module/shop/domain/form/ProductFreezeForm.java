package com.petlife.life.back.module.shop.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * ProductFreezeForm
 * </p>
 * 商品冻结表单
 * @author han
 * @Date 2026/3/21 21:54
 */
@Data
public class ProductFreezeForm {

    @Schema(description = "商品id")
    private String productId;

    @Schema(description = "冻结原因")
    private String freezeReason;

    @Schema(description = "商铺冻结时间类型")
    private ShopFreezeForm.FreezeTimeType freezeTimeType;

    @Schema(description = "自定义商铺冻结天数")
    private Integer customFreezeDays;

}
