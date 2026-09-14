package com.petlife.life.front.module.shop.module_product.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.shop.module_product.enums.ProductStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <p>
 * ShopProductVO
 * </p>
 *
 * @author han
 * @Date 2025/12/8 11:36
 */
@Data
@Accessors(chain = true)
public class ShopProductVO {

    @Schema(description = "商品id")
    private String id;

    @Schema(description = "商品编号(商家自定义,唯一)")
    private String productSn;

    @Schema(description = "商品标题")
    private String title;

    @Schema(description = "商品副标题")
    private String subTitle;

    @Schema(description = "商品类别")
    private String productType;

    @Schema(description = "库存状态(库存不足(少于stock的0.1)，库存充足，已售罄(0))")
    private String stockStatus;

    @Schema(description = "商品状态(0-下架/1-上架/2-审核中/3-封禁)")
    private ProductStatusEnum status;

    @Schema(description = "品牌名称")
    private String brandName;

    @Schema(description = "当前销售价")
    private Double currentPrice;

    @Schema(description = "市场价")
    private Double marketPrice;

    @Schema(description = "剩余库存")
    private Long stock;

    @Schema(description = "累计销量")
    private Long sales;

    @Schema(description = "商品主图")
    private String mainImage;

    @Schema(description = "商品轮播图")
    private String images;

    @Schema(description = "商品展示视频")
    private String videoUrl;

    @Schema(description = "商品累计评价数")
    private Long reviewCount;

    @Schema(description = "商品评分")
    private Double productScore;

    @Schema(description = "商品详细信息")
    private String detail;

    @Schema(description = "商品重量")
    private Double productWeight;

    @Schema(description = "商品质保信息")
    private String warrantyTip;

    @Schema(description = "商品上架时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime publishTime;

}
