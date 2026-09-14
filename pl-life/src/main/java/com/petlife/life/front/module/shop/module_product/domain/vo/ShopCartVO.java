package com.petlife.life.front.module.shop.module_product.domain.vo;

import com.petlife.life.front.module.shop.module_product.enums.CartStatusEnum;
import com.petlife.life.front.module.shop.module_product.enums.SelectStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;


/**
 * <p>
 * ShopCartVO
 * </p>
 *
 * @author han
 * @Date 2025/12/15 22:19
 */
@Data
@Accessors(chain = true)
public class ShopCartVO {

    @Schema(description = "主键id")
    private String id;

    @Schema(description = "商品id")
    private String productId;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "商品图片")
    private String mainImage;

    @Schema(description = "商品当前价格")
    private Double price;

    @Schema(description = "商品总价")
    private Double totalPrice;

    @Schema(description = "商品所属店铺名称")
    private String shopName;

    @Schema(description = "sku的id")
    private String skuId;

    @Schema(description = "sku规格文本")
    private String skuSpecText;

    @Schema(description = "商品库存")
    private Long stock;

    @Schema(description = "购买数量")
    private Integer quantity;

    @Schema(description = "是否选中(0-未选中/1-选中)")
    private SelectStatusEnum selected;

    @Schema(description = "商品是否有效(1-有效/2-无效)")
    private CartStatusEnum status;

    @Schema(description = "失效原因")
    private String invalidReason;

}
