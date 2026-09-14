package com.petlife.life.front.module.shop.module_product.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * <p>
 * ShopCartAddForm
 * </p>
 *
 * @author han
 * @Date 2025/12/16 14:25
 */
@Data
@Accessors(chain = true)
public class ShopCartAddForm {

    @Schema(description = "商品id")
    @NotNull(message = "商品id不能为空")
    private String productId;

    @Schema(description = "Sku ID")
    @NotNull(message = "Sku ID不能为空")
    private String skuId;

    @Schema(description = "购买商品数量")
    @NotNull(message = "购买商品数量不能为空")
    @Min(value = 1, message = "购买数量不能小于1")
    @Max(value = 99, message = "单次购买数量不能超过99")
    private Integer quantity;


}
