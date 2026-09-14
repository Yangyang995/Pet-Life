package com.petlife.life.front.module.shop.module_order.domain.vo;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.shop.module_order.enums.OrderCommentStatusEnum;
import com.petlife.life.front.module.shop.module_order.enums.PayStatusEnum;
import com.petlife.life.front.module.shop.module_order.enums.PayTypeEnum;
import com.petlife.life.front.module.shop.module_order.enums.ShopOrderStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * ShopOrderVO
 * </p>
 *
 * @author han
 * @Date 2026/4/5 15:35
 */
@Data
public class ShopOrderVO {

    @Schema(description = "订单ID")
    private String id;

    @Schema(description = "订单编号")
    private String orderSn;

    @Schema(description = "买家用户 ID")
    private Long userId;

    @Schema(description = "买家用户名")
    private String username;

    @Schema(description = "订单状态(0-待付款/1-待发货/2-待收货/3-待评价/4-已完成/5-已取消/6-退款中/7-退款完成)")
    private ShopOrderStatusEnum orderStatus;

    @Schema(description = "支付状态 (0-待支付/1-已支付/2-已退款)")
    private PayStatusEnum payStatus;

    @Schema(description = "订单过期时间")
    private LocalDateTime expireTime;

    @Schema(description = "用户收货地址 ID")
    private String addressId;

    @Schema(description = "订单总金额（商品金额 + 运费 - 优惠）")
    private BigDecimal totalAmount;

    @Schema(description = "实付金额（需支付的金额）")
    private BigDecimal payAmount;

    @Schema(description = "运费金额")
    private BigDecimal freightAmount;

    @Schema(description = "优惠总金额")
    private BigDecimal discountAmount;

    @Schema(description = "支付方式（1-支付宝/2-微信/3-银行卡）")
    private PayTypeEnum payType;

    @Schema(description = "支付时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime payTime;

    @Schema(description = "快递公司(缩写)(SF-顺丰/YTO-圆通/ZTO-中通/EMS-邮政/YD-韵达/HTKY-申通)")
    private String deliveryCompany;

    @Schema(description = "物快递单号")
    private String deliverySn;

    @Schema(description = "发货时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deliveryTime;

    @Schema(description = "收货时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime receiveTime;

    @Schema(description = "订单评价时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime commentTime;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "订单备注 (买家)")
    private String orderRemark;

    @Schema(description = "商户备注")
    private String shopNote;

    @Schema(description = "商品 ID")
    private String productId;

    @Schema(description = "商铺id")
    private String shopId;

    @Schema(description = "商铺名称")
    private String shopName;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "商品快照主图")
    private String productPic;

    @Schema(description = "SKU ID")
    private String skuId;

    @Schema(description = "SKU 快照 规格文本描述")
    private String specText;

    @Schema(description = "商品单价（购买时的价格）")
    private BigDecimal price;

    @Schema(description = "购买商品数量")
    private Integer quantity;

    @Schema(description = "订单评价状态（0-待评价/1-已评价/2-已追评）")
    private OrderCommentStatusEnum commentStatus;
}
