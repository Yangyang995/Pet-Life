package com.petlife.life.front.module.shop.module_order.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * <p>
 * InventoryDeductMessage
 * </p>
 * 库存扣减消息
 * @author han
 * @Date 2026/4/5 08:49
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryDeductMessage implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 订单号
     */
    private String orderSn;

    /**
     * SKU ID
     */
    private Long skuId;

    /**
     * 扣减数量
     */
    private Integer quantity;

    /**
     * 购买方式：1-购物车，2-立即购买
     */
    private Integer purchaseType;
}
