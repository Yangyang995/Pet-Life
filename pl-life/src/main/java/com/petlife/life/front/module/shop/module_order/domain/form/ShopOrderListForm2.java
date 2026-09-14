package com.petlife.life.front.module.shop.module_order.domain.form;

import com.petlife.base.common.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * ShopOrderListForm2
 * </p>
 *   商家查看订单列表(商户端)参数
 * @author han
 * @Date 2026/4/5 22:15
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ShopOrderListForm2 extends PageParam {

    @Schema(description = "订单编号")
    private String orderSn;

    @Schema(description = "买家用户名称")
    private String buyerName;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "快递公司编号")
    private String deliveryCompany;

    @Schema(description = "订单状态(1-待发货，2-待收货，3-待评价，4-退款中/售后)")
    private Integer listStatus = 0;



}
