package com.petlife.life.front.module.shop.module_order.domain.form;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.shop.module_order.enums.RefundStatusEnum;
import com.petlife.life.front.module.shop.module_order.enums.RefundTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * RefundHandleForm
 * </p>
 * 退款处理表单
 * @author han
 * @Date 2026/4/6 11:19
 */
@Data
public class RefundHandleForm {

    @Schema(description = "退款单ID")
    private String id;

    @Schema(description = "订单编号")
    private String orderSn;

    @Schema(description = "审核的退款状态(1-审核通过/2-审核拒绝)")
    private Integer status;

    @Schema(description = "商户处理备注")
    private String shopNote;

}
