package com.petlife.life.front.module.shop.module_product.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * <p>
 * ProductAddForm    商品添加表单
 * </p>
 *
 * @author han
 * @since 2025/11/15
 */
@Data
public class ProductAddForm {

      @Schema(description = "商品编号(必填项)")
      @NotBlank(message = "商品编号不能为空")
      private String productSn;

      @Schema(description = "商品主标题(必填项)")
      @NotBlank(message = "商品主标题不能为空")
      private String title;

      @Schema(description = "商品副标题(可选项)")
      private String subTitle;

      @Schema(description = "所属品牌(可选项)")
      private Long brand;

      @Schema(description = "商品父级类型(必须指定)")
      @NotNull(message = "商品父级类型不能为空")
      private Long typeParent;

      @Schema(description = "商品子级类型(可选项)")
      private Long typeChild;

      @Schema(description = "商品销售价(必填项)")
      @NotNull(message = "商品销售价不能为空")
      private Double currentPrice;

      @Schema(description = "市场价(可选项)")
      private Double marketPrice;

      @Schema(description = "原价(可选项)")
      private Double costPrice;

      @Schema(description = "商品总库存(所有sku库存之和)")
      private Long stock;

      @Schema(description = "商品主图(必填项)")
      @NotBlank(message = "商品主图不能为空")
      private String mainImage;

      @Schema(description = "轮播图(必填项,最多5张)")
      @NotBlank(message = "轮播图不能为空")
      private String images;

      @Schema(description = "商品视频(仅一个,可选项)")
      private String videoUrl;

      @Schema(description = "商品详情(可选项)")
      private String detail;

      @Schema(description = "商品质保信息(可选项)")
      private String warrantyTip;

}
