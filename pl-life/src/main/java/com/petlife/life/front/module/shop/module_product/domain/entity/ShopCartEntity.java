package com.petlife.life.front.module.shop.module_product.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.shop.module_product.enums.CartStatusEnum;
import com.petlife.life.front.module.shop.module_product.enums.SelectStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <p>
 * ShopCartEntity  购物车实体类
 * </p>
 *
 * @author han
 * @since 2025/11/13
 */
@Data
@TableName("t_shop_shopping_carts")
@Accessors(chain = true)
public class ShopCartEntity {
    @Schema(description = "主键id")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "用户id")
    private Long userId;

    @Schema(description = "商品id")
    private Long productId;

    @Schema(description = "店铺id")
    private Long shopId;

    @Schema(description = "sku的id")
    private Long skuId;

    @Schema(description = "sku规格")
    private String specText;

    @Schema(description = "商品价格")
    private Double price;

    @Schema(description = "商品总价")
    private Double totalPrice;

    @Schema(description = "购买数量")
    private Integer quantity;

    @Schema(description = "是否选中(0-未选中/1-选中)")
    private SelectStatusEnum selected;

    @Schema(description = "状态(1-有效/2-失效)")
    private CartStatusEnum status;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    @Schema(description = "删除标志(0-未删除/1-已删除)")
    private Integer isDeleted;

}
