package com.petlife.life.front.module.shop.module_order.z_inventory.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * <p>
 * InventoryDeductResult
 * </p>
 * 库存扣减结果封装
 * @author han
 * @Date 2026/4/3 21:41
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class InventoryDeductResult {

    private Boolean success;
    private Boolean available;
    private Map<String, Object> data;

}
