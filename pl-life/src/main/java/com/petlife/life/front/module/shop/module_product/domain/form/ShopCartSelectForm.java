package com.petlife.life.front.module.shop.module_product.domain.form;

import com.petlife.life.front.module.shop.module_product.enums.SelectStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * <p>
 * ShopCartSelectForm
 * </p>
 *
 * @author han
 * @Date 2025/12/16 22:34
 */
@Data
@Accessors(chain = true)
public class ShopCartSelectForm {

    @Schema(description = "购物车项ID")
    @NotNull(message = "购物车项ID不能为空")
    private String cartId;

    @Schema(description = "选中状态(0-取消选中/1-选中)")
    @NotNull(message = "选中状态不能为空")
    private SelectStatusEnum selected;

}
