package com.petlife.life.front.module.shop.module_order.z_inventory.service.impl;

import com.petlife.life.front.module.shop.module_order.config.OrderRabbitMQConfig;
import com.petlife.life.front.module.shop.module_order.domain.dto.InventoryDeductMessage;
import com.petlife.life.front.module.shop.module_order.z_inventory.service.SkuInventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * <p>
 * InventoryDeductConsumer
 * </p>
 * 库存扣减消费者
 * @author han
 * @Date 2026/4/5 08:40
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class InventoryDeductConsumer {

    private final SkuInventoryService skuInventoryService;

    /**
     * 监听库存扣减队列
     */
    @RabbitListener(queues = OrderRabbitMQConfig.INVENTORY_DEDUCT_QUEUE)
    public void handleInventoryDeduct(InventoryDeductMessage message) {
        try {
            log.info("收到库存扣减消息，orderSn: {}, skuId: {}, quantity: {}",
                    message.getOrderSn(), message.getSkuId(), message.getQuantity());

            // 确认库存扣减（将锁定库存转为实际扣减）
            skuInventoryService.confirmInventoryDeduction(
                    message.getSkuId(),
                    message.getOrderSn()
            );

            log.info("库存扣减成功，orderSn: {}, skuId: {}",
                    message.getOrderSn(), message.getSkuId());

        } catch (Exception e) {
            log.error("库存扣减失败，orderSn: {}, skuId: {}",
                    message.getOrderSn(), message.getSkuId(), e);
            // 这里可以触发重试或告警
            throw e; // 抛出异常触发 RabbitMQ 重试机制
        }
    }




}
