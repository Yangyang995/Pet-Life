package com.petlife.life.front.module.shop.module_order.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.shop.module_order.enums.RefundStatusEnum;
import com.petlife.life.front.module.shop.module_order.enums.RefundTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * RefundApplyVO
 * </p>
 * 商户查看退款申请列表
 * @author han
 * @Date 2026/4/6 11:39
 */
@Data
public class RefundApplyVO {

    @Schema(description = "退款单ID")
    private String id;

    @Schema(description = "订单ID")
    private String orderId;

    @Schema(description = "订单编号")
    private String orderSn;

    @Schema(description = "退款类型(1-仅退款/2-退款退货)")
    private RefundTypeEnum refundType;

    @Schema(description = "状态(0-待商家审核/1-审核通过/2-审核拒绝/3-用户已发货/4-商家已收货（待退款）/5-退款成功（完成）)")
    private RefundStatusEnum refundStatus;

    @Schema(description = "退款金额(不能超过实付金额)")
    private BigDecimal refundAmount;

    @Schema(description = "用户退款原因")
    private String reason;

    @Schema(description = "退款凭证图片")
    private String images;

    @Schema(description = "商品主图")
    private String productMainImage;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "sku规格")
    private String specText;

    @Schema(description = "商户审核理由")
    private String shopNote;

    @Schema(description = "退款时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime refundTime;


}
