package com.petlife.life.front.module.shop.module_product.domain.vo;

import com.petlife.life.front.module.shop.module_product.enums.SkuStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * <p>
 * ShopSkuListVO
 * </p>
 *
 * @author han
 * @Date 2025/12/10 21:34
 */
@Data
@Accessors(chain = true)
public class ShopSkuListVO {

    @Schema(description = "skuID")
    private String skuId;

    @Schema(description = "sku编号(商家自定义)")
    private String skuSn;

    @Schema(description = "sku组合文本")
    private String specText;

    @Schema(description = "sku销售价格")
    private Double sellPrice;

    @Schema(description = "sku库存")
    private Long stock;

    @Schema(description = "sku库存状态:库存不足(少于stock的0.1)，库存充足，已售罄(0)")
    private String stockStatus;

    @Schema(description = "当前sku累计销量")
    private Long sales;

    @Schema(description = "sku状态（0-下架，1-上架，2-缺货，3-审核中）")
    private SkuStatusEnum status;


}
