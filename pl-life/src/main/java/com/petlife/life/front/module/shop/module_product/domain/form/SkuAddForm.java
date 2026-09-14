package com.petlife.life.front.module.shop.module_product.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;

/**
 * <p>
 * SkuAddForm
 * </p>
 *
 * @author han
 * @since 2025/11/21
 */
@Data
public class SkuAddForm {
    @Schema(description = "sku编号(商家自定义)")
    @NotBlank(message = "SKU编号不能为空")
    private String skuSn;

    @Schema(description = "sku规格组合(json格式)")
    @NotEmpty(message = "SKU规格不能为空")
    private Map<String,Object> specJson;

    @Schema(description = "sku销售价格(元)")
    @NotNull(message = "SKU销售价格不能为空")
    private Double price;

    @Schema(description = "sku市场价/划线价")
    private Double marketPrice;

    @Schema(description = "sku成本价")
    private Double costPrice;

    @Schema(description = "当前sku库存")
    @NotNull(message = "SKU库存不能为空")
    private Long stock;

    @Schema(description = "SKU图片（如不同颜色的商品图，无则用商品主图）")
    private String imageUrl;

    @Schema(description = "商品重量(单位:kg)")
    private Double weight;

    @Schema(description = "商品体积(单位:m³)")
    private Double volume;
}
