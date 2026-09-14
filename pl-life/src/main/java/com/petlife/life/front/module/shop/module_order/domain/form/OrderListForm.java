package com.petlife.life.front.module.shop.module_order.domain.form;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.base.common.domain.PageParam;
import com.petlife.life.front.module.shop.module_order.enums.PayStatusEnum;
import com.petlife.life.front.module.shop.module_order.enums.PayTypeEnum;
import com.petlife.life.front.module.shop.module_order.enums.ShopOrderStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * OrderListForm
 * </p>
 *
 * @author han
 * @Date 2026/4/5 11:13
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class OrderListForm extends PageParam {

    @Schema(description = "订单编号")
    private String orderSn;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "快递单号")
    private String deliverySn;

    @Schema(description = "订单状态(1-待付款，2-待发货，3-待收货，4-退款/售后)")
    private Integer listStatus = 0;

}
