package com.petlife.life.back.module.shop.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.shop.module_product.enums.SkuStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * SkuListVO
 * </p>
 *  sku列表vo
 * @author han
 * @Date 2026/3/22 08:36
 */
@Data
public class SkuListVO {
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

    @Schema(description = "sku价格(元)")
    private Double price;

    @Schema(description = "sku市场价/划线价")
    private Double marketPrice;

    @Schema(description = "sku成本价")
    private Double costPrice;

    @Schema(description = "当前sku库存")
    private Long stock;

    @Schema(description = "当前sku累计销量")
    private Long sales;

    @Schema(description = "SKU图片（如不同颜色的商品图，无则用商品主图）")
    private String imageUrl;

    @Schema(description = "商品重量(单位:kg)")
    private Double weight;

    @Schema(description = "商品体积(单位:m³)")
    private Double volume;

    @Schema(description = "sku状态(0-下架,1-上架,2-缺货,3-审核中,4-审核通过,5-审核不通过)")
    private SkuStatusEnum status;

    @Schema(description = "上架时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime publishTime;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    @Schema(description = "删除标志(0-未删除/1-已删除)")
    private Integer isDeleted;

}
