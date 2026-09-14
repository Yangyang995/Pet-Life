package com.petlife.life.front.module.shop.module_order.z_inventory.service;

import com.petlife.life.front.module.shop.module_order.z_inventory.domain.InventoryDeductResult;

public interface SkuInventoryService {

    /**
     * 预扣减 SKU 库存
     * @param skuId SKU ID
     * @param quantity 扣减数量
     * @param orderId 订单 ID（用于幂等性）
     * @param lockSeconds 锁定时间（秒）
     * @return 扣减结果
     */
    InventoryDeductResult deductInventory(Long skuId, int quantity, String orderId, int lockSeconds);


    /**
     * 确认库存扣减（支付成功后）
     * @param skuId SKU ID
     * @param orderId 订单 ID
     */
    void confirmInventoryDeduction(Long skuId, String orderId);


    /**
     * 释放锁定库存（订单取消/超时）
     * @param skuId SKU ID
     * @param orderId 订单 ID
     */
    void releaseLockedInventory(Long skuId, String orderId);


    /**
     * 恢复库存
     * @param skuId SKU ID
     * @param quantity 恢复数量
     */
    void restoreInventory(Long skuId, int quantity);

}
