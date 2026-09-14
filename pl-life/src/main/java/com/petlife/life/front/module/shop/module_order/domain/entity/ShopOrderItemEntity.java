package com.petlife.life.front.module.shop.module_order.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.shop.module_order.enums.OrderCommentStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * ShopOrderItemEntity
 * </p>
 * 商品订单明细实体类
 * @author han
 * @Date 2026/3/31 22:08
 */
@Data
@TableName("t_shop_order_item")
@Accessors(chain = true)
public class ShopOrderItemEntity {

    @Schema(description = "订单明细 ID")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "订单 ID（关联 t_shop_order 表）")
    private Long orderId;

    @Schema(description = "订单编号（冗余字段，方便查询）")
    private String orderSn;

    @Schema(description = "商品 ID")
    private Long productId;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "商品快照主图")
    private String productPic;

    @Schema(description = "SKU ID")
    private Long skuId;

    @Schema(description = "SKU 快照 规格文本描述")
    private String specText;

    @Schema(description = "商品单价（购买时的价格）")
    private BigDecimal price;

    @Schema(description = "商品数量")
    private Integer quantity;

    @Schema(description = "小计金额（price * quantity）")
    private BigDecimal totalPrice;

    @Schema(description = "评价状态（0-待评价/1-已评价/2-已追评）")
    private OrderCommentStatusEnum commentStatus;

    @Schema(description = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    @Schema(description = "逻辑删除（0-未删/1-已删）")
    @TableLogic
    private Integer isDeleted;

    @Schema(description = "删除时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deletedTime;

}
