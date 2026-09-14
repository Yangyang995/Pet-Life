package com.petlife.life.front.module.shop.module_product.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.shop.module_product.enums.SkuStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <p>
 * ShopSkuVO
 * </p>
 *
 * @author han
 * @Date 2025/12/10 21:37
 */
@Data
@Accessors(chain = true)
public class ShopSkuVO {

    @Schema(description = "skuID")
    private String skuId;

    @Schema(description = "商品id")
    private String productId;

    @Schema(description = "sku编号(商家自定义)")
    private String skuSn;

    @Schema(description = "sku组合文本(前端展示)")
    private String specText;

    @Schema(description = "sku销售价")
    private Double price;

    @Schema(description = "sku市场价/划线价")
    private Double marketPrice;

    @Schema(description = "sku成本价")
    private Double costPrice;

    @Schema(description = "当前sku库存")
    private Long stock;

    @Schema(description = "sku库存状态:库存不足(少于stock的0.1)，库存充足，已售罄(0)")
    private String stockStatus;

    @Schema(description = "当前sku累计销量")
    private Long sales;

    @Schema(description = "SKU图片（如不同颜色的商品图，无则用商品主图）")
    private String imageUrl;

    @Schema(description = "商品重量(单位:kg)")
    private Double weight;

    @Schema(description = "商品体积(单位:m³)")
    private Double volume;

    @Schema(description = "sku状态（0-下架，1-上架，2-缺货，3-审核中）")
    private SkuStatusEnum status;

    @Schema(description = "上架时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime publishTime;

}
