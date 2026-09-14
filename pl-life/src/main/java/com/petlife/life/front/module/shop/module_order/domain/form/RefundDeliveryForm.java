package com.petlife.life.front.module.shop.module_order.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * RefundDeliveryForm
 * </p>
 *
 * @author han
 * @Date 2026/4/6 11:51
 */
@Data
public class RefundDeliveryForm {

    @Schema(description = "退款单ID")
    private String refundId;


}
