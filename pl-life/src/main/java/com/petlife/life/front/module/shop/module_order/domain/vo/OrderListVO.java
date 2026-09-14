package com.petlife.life.front.module.shop.module_order.domain.vo;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.shop.module_order.enums.PayStatusEnum;
import com.petlife.life.front.module.shop.module_order.enums.PayTypeEnum;
import com.petlife.life.front.module.shop.module_order.enums.ShopOrderStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * OrderListVO
 * </p>
 * 订单列表VO
 * @author han
 * @Date 2026/4/5 11:12
 */
@Data
public class    OrderListVO {

    @Schema(description = "订单主键 ID")
    private String id;

    @Schema(description = "订单编号")
    private String orderSn;

    @Schema(description = "买家用户 ID")
    private Long userId;

    @Schema(description = "商铺名称")
    private String shopName;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "商品购买数量")
    private Integer quantity;

    @Schema(description = "sku id")
    private String skuId;

    @Schema(description = "sku 规格")
    private String specText;

    @Schema(description = "商品主图")
    private String productMainImg;

    @Schema(description = "商品质保信息")
    private String warrantyInfo;

    @Schema(description = "订单状态(0-待付款/1-待发货/2-待收货/3-待评价/4-已完成/5-已取消/6-退款中/7-退款完成)")
    private ShopOrderStatusEnum orderStatus;

    @Schema(description = "支付状态 (0-待支付/1-已支付/2-已退款)")
    private PayStatusEnum payStatus;

    @Schema(description = "订单过期时间")
    private LocalDateTime expireTime;

    @Schema(description = "用户收货地址 ID）")
    private Long addressId;

    @Schema(description = "订单总金额（商品金额 + 运费 - 优惠）")
    private BigDecimal totalAmount;

    @Schema(description = "实付金额（需支付的金额）")
    private BigDecimal payAmount;


}
