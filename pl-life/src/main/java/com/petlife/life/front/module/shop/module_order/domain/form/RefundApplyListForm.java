package com.petlife.life.front.module.shop.module_order.domain.form;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.base.common.domain.PageParam;
import com.petlife.life.front.module.shop.module_order.enums.RefundStatusEnum;
import com.petlife.life.front.module.shop.module_order.enums.RefundTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * RefundApplyListForm
 * </p>
 *
 * @author han
 * @Date 2026/4/6 11:44
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class RefundApplyListForm extends PageParam {

    @Schema(description = "订单编号")
    private String orderSn;

    @Schema(description = "退款类型(1-仅退款/2-退款退货)")
    private Integer refundType;

    @Schema(description = "退款状态(0-待商家审核/1-审核通过/2-审核拒绝/3-用户已发货/4-商家已收货（待退款）/5-退款成功（完成）)")
    private Integer status;

    @Schema(description = "原因")
    private String reason;


}
