package com.petlife.life.front.module.shop.module_order.domain.form;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * OrderShipForm
 * </p>
 * 订单发货表单
 * @author han
 * @Date 2026/4/5 20:51
 */
@Data
public class OrderShipForm {

    @Schema(description = "订单号")
    @NotNull(message = "订单号不能为空")
    private String orderSn;

    @Schema(description = "快递公司(可选：SF-顺丰/YTO-圆通/ZTO-中通/YD-韵达/HT-申通/JD-京东/EMS-中国邮政/JT-极兔")
    @NotNull(message = "快递公司不能为空")
    private String deliveryCompany;

    /*@Schema(description = "快递单号")
    private String deliverySn;*/

    /*@Schema(description = "发货时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deliveryTime;*/

    @Schema(description = "商户备注")
    private String shopNote;


}
