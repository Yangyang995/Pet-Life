package com.petlife.life.front.module.shop.module_product.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Map;

/**
 * <p>
 * SkuUpdateForm
 * </p>
 *
 * @author han
 * @since 2025/11/24
 */
@Data
@Accessors(chain = true)
public class SkuUpdateForm {
    @Schema(description = "skuID")
    private String skuId;

    @Schema(description = "sku编号(商家自定义)")
    private String skuSn;

    @Schema(description = "sku规格组合(json格式)")
    private Map<String,Object> specJson;

    @Schema(description = "sku销售价格(元)")
    private Double price;

    @Schema(description = "sku市场价/划线价")
    private Double marketPrice;

    @Schema(description = "sku成本价")
    private Double costPrice;

    @Schema(description = "当前sku库存")
    private Long stock;

    @Schema(description = "SKU图片（如不同颜色的商品图，无则用商品主图）")
    private String imageUrl;

    @Schema(description = "商品重量(单位:kg)")
    private Double weight;

    @Schema(description = "商品体积(单位:m³)")
    private Double volume;

}
