package com.petlife.life.front.module.shop.module_product.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * <p>
 * ShopCartUpdateForm
 * </p>
 *
 * @author han
 * @Date 2025/12/16 22:22
 */
@Data
@Accessors(chain = true)
public class ShopCartUpdateForm {

    @Schema(description = "购物车记录id(商品在购物车中的记录id)")
    private String cartId;

    @Schema(description = "商品数量")
    private Integer quantity;
}
