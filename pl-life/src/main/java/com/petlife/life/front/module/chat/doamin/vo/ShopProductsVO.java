package com.petlife.life.front.module.chat.doamin.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class ShopProductsVO {
    @Schema(description = "商品id")
    private String id;
    @Schema(description = "商品标题")
    private String title;
    @Schema(description = "当前销售价")
    private Double currentPrice;
    @Schema(description = "累计销量")
    private Long sales;
    @Schema(description = "商品主图")
    private String mainImage;

}
