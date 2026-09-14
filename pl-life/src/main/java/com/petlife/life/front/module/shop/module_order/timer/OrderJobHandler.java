package com.petlife.life.front.module.shop.module_order.timer;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.petlife.life.front.module.shop.module_order.domain.entity.ShopOrderEntity;
import com.petlife.life.front.module.shop.module_order.domain.entity.ShopOrderItemEntity;
import com.petlife.life.front.module.shop.module_order.enums.PayStatusEnum;
import com.petlife.life.front.module.shop.module_order.enums.ShopOrderStatusEnum;
import com.petlife.life.front.module.shop.module_order.mapper.ShopOrderItemMapper;
import com.petlife.life.front.module.shop.module_order.mapper.ShopOrderMapper;
import com.petlife.life.front.module.shop.module_order.z_inventory.service.SkuInventoryService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * OrderJobHandler
 * </p>
 * 订单定时任务处理器
 * @author han
 * @Date 2026/4/5 09:20
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class OrderJobHandler {

    private final ShopOrderMapper shopOrderMapper;
    private final ShopOrderItemMapper shopOrderItemMapper;
    private final SkuInventoryService skuInventoryService;

    /*
     * 定时关闭超时未支付的订单
     *
     * XXL-JOB 配置说明：
     * - 执行器：选择对应的执行器
     * - 任务描述：关闭超时未支付订单
     */
    //  - Cron表达式：0 */1 * * * ? （每分钟执行一次）
    /*  运行模式：BEAN
        JobHandler：closeExpiredOrders
      - 路由策略：第一个
      - 阻塞处理策略：单机串行
      - 任务超时时间：60秒
      - 失败重试次数：0
    @param param 任务参数（可选）
    @return 执行结果
     */
    //@XxlJob("closeExpiredOrders")
    @Scheduled(cron = "0 */1 * * * ?")
    public void closeExpiredOrders() {
        log.info("========== 开始执行订单超时关闭任务 ==========");

        try {
            LocalDateTime now = LocalDateTime.now();

            // 查询所有超时未支付的订单
            List<ShopOrderEntity> expiredOrders = shopOrderMapper.selectList(
                    new QueryWrapper<ShopOrderEntity>()
                            .eq("order_status", ShopOrderStatusEnum.WAIT_PAY)
                            .eq("pay_status", PayStatusEnum.WAIT_PAY)
                            .lt("expire_time", now)  // 过期时间小于当前时间
                            .eq("is_deleted", 0)
            );

            if (expiredOrders == null || expiredOrders.isEmpty()) {
                log.info("没有需要关闭的超时订单");
                return;
            }

            log.info("发现 {} 个超时未支付订单，开始处理...", expiredOrders.size());

            int successCount = 0;
            int failCount = 0;

            // 逐个处理超时订单
            for (ShopOrderEntity order : expiredOrders) {
                try {
                    boolean result = closeSingleOrder(order);
                    if (result) {
                        successCount++;
                    } else {
                        failCount++;
                    }
                } catch (Exception e) {
                    failCount++;
                    log.error("关闭订单失败，orderSn: {}", order.getOrderSn(), e);
                }
            }

            log.info("========== 订单超时关闭任务执行完成，成功: {}, 失败: {} ==========",
                    successCount, failCount);

            //return ReturnT.SUCCESS;

        } catch (Exception e) {
            log.error("订单超时关闭任务执行异常", e);
            //return new ReturnT<>(ReturnT.FAIL_CODE, "任务执行异常: " + e.getMessage());
        }
    }

    /*
     * 关闭单个订单
     *
     * @param order 订单实体
     * @return 是否成功
     */
    private boolean closeSingleOrder(ShopOrderEntity order) {
        String orderSn = order.getOrderSn();
        log.info("开始关闭超时订单，orderSn: {}, userId: {}, expireTime: {}",
                orderSn, order.getUserId(), order.getExpireTime());

        try {
            // 再次校验订单状态（防止并发问题）
            ShopOrderEntity currentOrder = shopOrderMapper.selectOne(
                    new QueryWrapper<ShopOrderEntity>()
                            .eq("order_sn", orderSn)
                            .eq("order_status", ShopOrderStatusEnum.WAIT_PAY)
                            .eq("pay_status", PayStatusEnum.WAIT_PAY)
                            .eq("is_deleted", 0)
            );

            if (currentOrder == null) {
                log.warn("订单状态已变更或已删除，无需关闭，orderSn: {}", orderSn);
                return true;
            }

            int updateResult = shopOrderMapper.cancelOrderById(currentOrder.getOrderSn());
            if (updateResult <= 0) {
                log.error("订单关闭失败，orderSn: {}", orderSn);
                return false;
            }

            // 释放预扣的库存（如果是立即购买产生的订单）
            releaseOrderInventory(orderSn);

            log.info("订单关闭成功，orderSn: {}, 库存已释放", orderSn);
            return true;

        } catch (Exception e) {
            log.error("关闭订单异常，orderSn: {}", orderSn, e);
            return false;
        }
    }

    /*
     * 释放订单预扣的库存
     *
     * @param orderSn 订单号
     */
    private void releaseOrderInventory(String orderSn) {
        try {
            // 查询订单项
            List<ShopOrderItemEntity> orderItems = shopOrderItemMapper.selectList(
                    new QueryWrapper<ShopOrderItemEntity>()
                            .eq("order_sn", orderSn)
            );

            if (orderItems == null || orderItems.isEmpty()) {
                log.warn("订单项不存在，无需释放库存，orderSn: {}", orderSn);
                return;
            }

            // 释放每个订单项的库存
            for (ShopOrderItemEntity item : orderItems) {
                try {
                    skuInventoryService.releaseLockedInventory(item.getSkuId(), orderSn);
                    log.info("库存释放成功，orderSn: {}, skuId: {}, quantity: {}",
                            orderSn, item.getSkuId(), item.getQuantity());
                } catch (Exception e) {
                    log.error("库存释放失败，orderSn: {}, skuId: {}", orderSn, item.getSkuId(), e);
                    // 库存释放失败不影响订单关闭，记录日志即可
                    // 实际项目中应该有补偿机制
                }
            }

        } catch (Exception e) {
            log.error("释放订单库存异常，orderSn: {}", orderSn, e);
        }
    }

}
