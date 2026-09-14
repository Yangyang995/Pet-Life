package com.petlife.life.front.module.shop.module_order.util;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.petlife.life.front.module.shop.module_order.domain.entity.ShopOrderEntity;
import com.petlife.life.front.module.shop.module_order.domain.entity.ShopOrderItemEntity;
import com.petlife.life.front.module.shop.module_order.enums.ShopOrderStatusEnum;
import com.petlife.life.front.module.shop.module_order.mapper.ShopOrderItemMapper;
import com.petlife.life.front.module.shop.module_order.mapper.ShopOrderMapper;
import com.petlife.life.front.module.shop.module_order.z_inventory.service.SkuInventoryService;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * OrderTimeoutCloseJob
 * </p>
 * 订单超时关闭任务
 * @author han
 * @Date 2026/4/3 20:08
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderTimeoutCloseJob {

    private final ShopOrderMapper shopOrderMapper;
    private final SkuInventoryService skuInventoryService;
    private final ShopOrderItemMapper shopOrderItemMapper;

    /**
     * 自动关闭超时未支付订单
     * 定时任务：每分钟执行一次
     */
    @XxlJob("closeTimeoutShopOrders")
    public void closeTimeoutOrders() {
        try {
            XxlJobHelper.log("开始执行超时订单关闭任务");

            LocalDateTime now = LocalDateTime.now();

            // 查询所有已过期的待支付订单
            List<ShopOrderEntity> timeoutOrders = shopOrderMapper.selectList(
                    new LambdaQueryWrapper<ShopOrderEntity>()
                            .eq(ShopOrderEntity::getOrderStatus, ShopOrderStatusEnum.WAIT_PAY)
                            .lt(ShopOrderEntity::getExpireTime, now)
                            .last("LIMIT 1000") // 批量处理，避免一次处理太多
            );

            if (timeoutOrders.isEmpty()) {
                XxlJobHelper.log("没有超时的订单需要处理");
                return;
            }

            int successCount = 0;
            int failCount = 0;

            for (ShopOrderEntity order : timeoutOrders) {
                try {
                    // 再次检查订单状态（防止并发处理）
                    ShopOrderEntity freshOrder = shopOrderMapper.selectById(order.getId());
                    if (freshOrder == null || freshOrder.getOrderStatus() != ShopOrderStatusEnum.WAIT_PAY) {
                        continue;
                    }

                    // 更新订单状态为已取消
                    int updated = shopOrderMapper.update(null,
                            new UpdateWrapper<ShopOrderEntity>()
                                    .set("order_status", ShopOrderStatusEnum.CANCELLED.getValue())
                                    .set("update_time", LocalDateTime.now())
                                    .eq("id", order.getId())
                                    .eq("order_status", ShopOrderStatusEnum.WAIT_PAY.getValue())
                    );

                    if (updated > 0) {
                        // 释放预扣的库存
                        List<ShopOrderItemEntity> orderItems = shopOrderItemMapper.selectList(
                                new LambdaQueryWrapper<ShopOrderItemEntity>()
                                        .eq(ShopOrderItemEntity::getOrderSn, order.getOrderSn())
                        );

                        for (ShopOrderItemEntity item : orderItems) {
                            skuInventoryService.releaseLockedInventory(
                                    item.getSkuId(),
                                    order.getOrderSn()
                            );
                        }

                        successCount++;
                        XxlJobHelper.log("订单已自动关闭，orderNo: {}", order.getOrderSn());
                    } else {
                        failCount++;
                        XxlJobHelper.log("订单关闭失败，orderNo: {}", order.getOrderSn());
                    }

                } catch (Exception e) {
                    failCount++;
                    XxlJobHelper.log("订单关闭异常，orderNo: {}, error: {}", order.getOrderSn(), e.getMessage());
                }
            }

            XxlJobHelper.log("任务执行完成，成功：{}, 失败：{}", successCount, failCount);

        } catch (Exception e) {
            XxlJobHelper.log("超时订单关闭任务异常：" + e.getMessage());
            throw e;
        }
    }
}
