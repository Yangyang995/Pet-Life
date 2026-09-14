package com.petlife.life.front.module.shop.module_order.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.shop.module_order.enums.PayStatusEnum;
import com.petlife.life.front.module.shop.module_order.enums.PayTypeEnum;
import com.petlife.life.front.module.shop.module_order.enums.ShopOrderStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * ShopOrderEntity
 * </p>
 * 订单实体类
 * @author han
 * @Date 2026/3/26 17:27
 */
@Data
@TableName("t_shop_order")
@Accessors(chain = true)
public class ShopOrderEntity {

    @Schema(description = "订单主键 ID")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "订单编号（唯一）")
    private String orderSn;

    @Schema(description = "买家用户 ID")
    private Long userId;

    @Schema(description = "订单状态(0-待付款/1-待发货/2-待收货/3-待评价/4-已完成/5-已取消/6-退款中/7-退款完成)")
    private ShopOrderStatusEnum orderStatus;

    @Schema(description = "支付状态 (0-待支付/1-已支付/2-已退款)")
    private PayStatusEnum payStatus;

    @Schema(description = "订单过期时间（用于自动关闭）")
    private LocalDateTime expireTime;

    @Schema(description = "用户收货地址 ID（关联用户地址表）")
    private Long addressId;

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

    @Schema(description = "退款原因(前端可自选)")
    private String refundReason;

    @Schema(description = "订单备注 (买家)")
    private String orderRemark;

    @Schema(description = "商户备注")
    private String shopNote;

}
