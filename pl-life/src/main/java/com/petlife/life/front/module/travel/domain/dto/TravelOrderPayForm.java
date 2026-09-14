package com.petlife.life.front.module.travel.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "旅游订单支付表单（占位，后续可接支付渠道）")
public class TravelOrderPayForm {

    @Schema(description = "实付金额，不传则默认等于订单总金额")
    private BigDecimal actualAmount;
}
