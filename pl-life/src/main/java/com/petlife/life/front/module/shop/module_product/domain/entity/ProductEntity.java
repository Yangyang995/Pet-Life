package com.petlife.life.front.module.shop.module_product.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.shop.module_product.enums.ProductStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <p>
 * ProductEntity 商品实体类
 * </p>
 *
 * @author han
 * @since 2025/11/13
 */
@Data
@TableName("t_shop_product")
@Accessors(chain = true)
public class ProductEntity {
    @Schema(description = "商品id")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "商铺id")
    private Long shopId;

    @Schema(description = "商品编号(商家自定义,唯一)")
    private String productSn;

    @Schema(description = "商品标题")
    private String title;

    @Schema(description = "商品副标题")
    private String subTitle;

    @Schema(description = "商品所属分类")
    private Long categoryId;

    @Schema(description = "商品所属品牌id")
    private Long brandId;

    @Schema(description = "商品类型id")
    private Long typeId;

    @Schema(description = "销售价(元)")
    private Double currentPrice;

    @Schema(description = "市场价(元)")
    private Double marketPrice;

    @Schema(description = "成本价(元)")
    private Double costPrice;

    @Schema(description = "总库存")
    private Long stock;

    @Schema(description = "累计销量")
    private Long sales;

    @Schema(description = "商品主图")
    private String mainImage;

    @Schema(description = "轮播图(最多5张)")
    private String images;

    @Schema(description = "商品视频url")
    private String videoUrl;

    @Schema(description = "商品状态(0-下架/1-上架/2-审核中/3-封禁/4-审核通过/5-审核不通过)")
    private ProductStatusEnum status;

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

    @Schema(description = "商品累计评价数")
    private Long reviewCount;

    @Schema(description = "商品评分")
    private Double productScore;

    @Schema(description = "商品详情")
    private String detail;

    @Schema(description = "商品重量")
    private Double productWeight;

    @Schema(description = "商品质保提示")
    private String warrantyTip;

}
