package com.petlife.life.front.module.shop.module_order.domain.form;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.shop.module_order.domain.entity.ShopOrderEntity;
import com.petlife.life.front.module.shop.module_order.enums.RefundStatusEnum;
import com.petlife.life.front.module.shop.module_order.enums.RefundTypeEnum;
import com.petlife.life.front.module.shop.module_order.mapper.ShopOrderMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * RefundApplyForm
 * </p>
 * 退款申请表单
 * @author han
 * @Date 2026/4/6 09:45
 */
@Data
public class RefundApplyForm {

    @Schema(description = "订单编号")
    @NotBlank(message = "订单编号不能为空")
    private String orderSn;

    @Schema(description = "退款类型(1-仅退款/2-退款退货)")
    @NotNull(message = "退款类型不能为空")
    private RefundTypeEnum refundType;

    @Schema(description = "退款金额(不能超过实付金额)")
    private BigDecimal refundAmount;

    @Schema(description = "原因")
    private String reason;

    @Schema(description = "退款凭证图片(最多5张图片)")
    private String images;

}
