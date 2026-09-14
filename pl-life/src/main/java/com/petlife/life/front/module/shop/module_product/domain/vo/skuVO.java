package com.petlife.life.front.module.shop.module_product.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * skuVO
 * </p>
 *
 * @author han
 * @since 2025/11/14
 */
@Data
public class skuVO {

    @Schema(description = "skuID")
    private String skuId;

    @Schema(description = "商品id")
    private String productId;

    @Schema(description = "sku编号(商家自定义)")
    private String skuSn;

    @Schema(description = "sku规格组合(json格式)")
    private String specJson;

    @Schema(description = "sku组合文本(前端展示)")
    private String specText;

    @Schema(description = "sku销售价")
    private Double price;

    @Schema(description = "SKU图片（如不同颜色的商品图，无则用商品主图）")
    private String imageUrl;

    @Schema(description = "商品重量(单位:kg)")
    private Double weight;

    @Schema(description = "商品体积(单位:m³)")
    private Double volume;

}
