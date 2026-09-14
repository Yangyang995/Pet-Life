package com.petlife.life.front.module.shop.module_product.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * ProductPageVO   商品分页时的VO
 * </p>
 *
 * @author han
 * @since 2025/11/15
 */
@Data
public class ProductPageVO {
    @Schema(description = "商品id")
    private String id;

    @Schema(description = "商铺名称")
    private String shopName;

    @Schema(description = "商品标题")
    private String title;

    @Schema(description = "商品副标题")
    private String subTitle;

    @Schema(description = "品牌名称")
    private String brandName;

    @Schema(description = "销售价")
    private Double currentPrice;

    @Schema(description = "累计销量")
    private Long sales;

    @Schema(description = "商品主图")
    private String mainImage;

    @Schema(description = "所在省份")
    private String province;

    @Schema(description = "所在城市")
    private String city;

    @Schema(description = "商品质保信息")
    private String warrantyTip;

}
