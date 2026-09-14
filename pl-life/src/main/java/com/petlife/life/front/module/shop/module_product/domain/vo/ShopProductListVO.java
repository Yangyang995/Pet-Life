package com.petlife.life.front.module.shop.module_product.domain.vo;

import com.petlife.life.front.module.shop.module_product.enums.ProductStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * ShopProductListVO
 * </p>
 *
 * @author han
 * @Date 2025/12/8 11:49
 */
@Data
public class ShopProductListVO {

      @Schema(description = "商品id")
      private String id;

      @Schema(description = "商品编号")
      private String productSn;

      @Schema(description = "商品名称")
      private String productName;

      @Schema(description = "商品主图")
      private String productMainImage;

      @Schema(description = "商品销量")
      private Long sales;

      @Schema(description = "商品类别")
      private String productType;

      @Schema(description = "商品售价")
      private Double price;

      @Schema(description = "商品品牌名称")
      private String brandName;

      @Schema(description = "商品库存")
      private Long stock;

      @Schema(description = "库存状态(库存不足(少于stock的0.1)，库存充足，已售罄(0))")
      private String stockStatus;

      @Schema(description = "商品状态(0-下架/1-上架/2-审核中/3-封禁)")
      private ProductStatusEnum status;

}
