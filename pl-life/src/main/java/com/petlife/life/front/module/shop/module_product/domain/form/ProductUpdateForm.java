package com.petlife.life.front.module.shop.module_product.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * ProductUpdateForm  商品信息更新表单实体类
 * </p>
 *
 * @author han
 * @since 2025/11/15
 */
@Data
public class ProductUpdateForm {

    @Schema(description = "商品编号")
    private String productSn;

    @Schema(description = "商品标题")
    private String title;

    @Schema(description = "商品副标题")
    private String subTitle;

    @Schema(description = "所属品牌")
    private Long brandId;

    @Schema(description = "商品父级类型")
    private Long typeParent;

    @Schema(description = "商品子级类型")
    private Long typeChild;

    @Schema(description = "商品销售价")
    private Double currentPrice;

    @Schema(description = "市场价")
    private Double marketPrice;

    @Schema(description = "原价")
    private Double costPrice;

    @Schema(description = "商品库存")
    private Long stock;

    @Schema(description = "商品主图")
    private String mainImage;

    @Schema(description = "轮播图(最多5张)")
    private String images;

    @Schema(description = "商品视频(仅一个)")
    private String videoUrl;

    @Schema(description = "商品详情")
    private String detail;

    @Schema(description = "商品质保信息")
    private String warrantyTip;



}
