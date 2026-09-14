package com.petlife.life.front.module.shop.module_order.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.shop.module_order.enums.RefundStatusEnum;
import com.petlife.life.front.module.shop.module_order.enums.RefundTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * ShopOrderRefund
 * </p>
 *  订单退款实体类
 * @author han
 * @Date 2026/4/6 09:55
 */
@Data
@TableName("t_shop_order_refund")
@Accessors(chain = true)
public class ShopOrderRefundEntity {

    @Schema(description = "退款单ID")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单编号")
    private String orderSn;

    @Schema(description = "订单项ID")
    private Long orderItemId;

    @Schema(description = "退款类型(1-仅退款/2-退款退货)")
    private RefundTypeEnum refundType;

    @Schema(description = "退款状态(0-待商家审核/1-审核通过/2-审核拒绝/3-用户已发货/4-商家已收货（待退款）/5-退款成功（完成）)")
    private RefundStatusEnum refundStatus;

    @Schema(description = "退款金额(不能超过实付金额)")
    private BigDecimal refundAmount;

    @Schema(description = "原因")
    private String reason;

    @Schema(description = "退款凭证图片")
    private String images;

    @Schema(description = "商户审核理由")
    private String shopNote;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    @Schema(description = "删除标识")
    private Integer isDeleted;

    @Schema(description = "删除时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deletedTime;

}
