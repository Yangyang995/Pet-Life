package com.petlife.life.front.module.travel.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scripting.support.ResourceScriptSource;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Redis库存服务
 * 处理酒店房间库存的Redis操作
 */
@Slf4j
@Service
public class RedisInventoryService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private final DefaultRedisScript<Map> checkAndLockInventoryScript;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public RedisInventoryService() {
        this.checkAndLockInventoryScript = new DefaultRedisScript<>();
        this.checkAndLockInventoryScript.setResultType(Map.class);
        this.checkAndLockInventoryScript.setScriptSource(
                new ResourceScriptSource(new ClassPathResource("check_and_lock_inventory.lua"))
        );
    }

    /**
     * 检查并锁定库存
     * @param hotelId 酒店ID
     * @param roomTypeId 房型ID
     * @param checkIn 入住日期
     * @param checkOut 退房日期
     * @param quantity 下单数量
     * @param orderId 订单ID
     * @return 库存检查结果
     */
    public InventoryCheckResult checkAndLockInventory(Long hotelId, Long roomTypeId, 
                                                     LocalDate checkIn, LocalDate checkOut, 
                                                     Integer quantity, String orderId) {
        try {
            // 构建Redis键
            String redisKey = buildInventoryKey(hotelId, roomTypeId);
            
            // 准备参数
            List<String> keys = Collections.singletonList(redisKey);
            List<String> args = Arrays.asList(
                    checkIn.format(dateFormatter),
                    checkOut.format(dateFormatter),
                    quantity.toString(),
                    orderId
            );

            // 执行Lua脚本
            Map<String, Object> result = redisTemplate.execute(
                    checkAndLockInventoryScript,
                    keys,
                    args.toArray()
            );

            return parseResult(result);
            
        } catch (Exception e) {
            log.error("检查并锁定库存失败，酒店ID: {}, 房型ID: {}, 订单ID: {}", 
                    hotelId, roomTypeId, orderId, e);
            return InventoryCheckResult.error("系统异常：" + e.getMessage());
        }
    }

    /**
     * 释放锁定的库存
     * @param hotelId 酒店ID
     * @param roomTypeId 房型ID
     * @param orderId 订单ID
     */
    public void releaseLockedInventory(Long hotelId, Long roomTypeId, String orderId) {
        try {
            String lockKey = buildInventoryKey(hotelId, roomTypeId) + ":lock:" + orderId;
            
            // 获取锁定信息
            Map<Object, Object> lockInfo = redisTemplate.opsForHash().entries(lockKey);
            if (lockInfo.isEmpty()) {
                log.warn("未找到锁定记录，订单ID: {}", orderId);
                return;
            }

            // 恢复库存
            String lockedDatesStr = (String) lockInfo.get("lockedDates");
            Integer lockedQuantity = Integer.parseInt((String) lockInfo.get("quantity"));
            
            if (lockedDatesStr != null && !lockedDatesStr.isEmpty()) {
                String[] dates = lockedDatesStr.split(",");
                String inventoryKey = buildInventoryKey(hotelId, roomTypeId);
                
                for (String date : dates) {
                    // 恢复库存
                    redisTemplate.opsForHash().increment(inventoryKey, date, lockedQuantity);
                }
            }

            // 删除锁定记录
            redisTemplate.delete(lockKey);
            
            log.info("库存释放成功，订单ID: {}", orderId);
            
        } catch (Exception e) {
            log.error("释放锁定库存失败，订单ID: {}", orderId, e);
        }
    }

    /**
     * 确认库存扣减（订单支付成功后调用）
     * @param hotelId 酒店ID
     * @param roomTypeId 房型ID
     * @param orderId 订单ID
     */
    public void confirmInventoryDeduction(Long hotelId, Long roomTypeId, String orderId) {
        try {
            String lockKey = buildInventoryKey(hotelId, roomTypeId) + ":lock:" + orderId;
            
            // 删除锁定记录（库存已经扣减，不需要恢复）
            Boolean deleted = redisTemplate.delete(lockKey);
            
            if (Boolean.TRUE.equals(deleted)) {
                log.info("库存扣减确认成功，订单ID: {}", orderId);
            } else {
                log.warn("未找到锁定记录，订单ID: {}", orderId);
            }
            
        } catch (Exception e) {
            log.error("确认库存扣减失败，订单ID: {}", orderId, e);
        }
    }

    /**
     * 构建库存Redis键
     */
    private String buildInventoryKey(Long hotelId, Long roomTypeId) {
        return "hotel:inv:avail:" + hotelId + ":" + roomTypeId;
    }

    /**
     * 解析Lua脚本返回结果
     */
    @SuppressWarnings("unchecked")
    private InventoryCheckResult parseResult(Map<String, Object> result) {
        if (result == null) {
            return InventoryCheckResult.error("执行结果为空");
        }

        if (result.containsKey("err")) {
            return InventoryCheckResult.error((String) result.get("err"));
        }

        Boolean success = (Boolean) result.get("success");
        Boolean available = (Boolean) result.get("available");
        String message = (String) result.get("message");

        if (Boolean.TRUE.equals(success) && Boolean.TRUE.equals(available)) {
            // 库存充足且锁定成功
            List<String> lockedDates = (List<String>) result.get("lockedDates");
            Map<String, Integer> availableQuantities = (Map<String, Integer>) result.get("availableQuantities");
            
            return InventoryCheckResult.success(lockedDates, availableQuantities, message);
        } else {
            // 库存不足
            List<String> insufficientDates = (List<String>) result.get("insufficientDates");
            Map<String, Integer> availableQuantities = (Map<String, Integer>) result.get("availableQuantities");
            
            return InventoryCheckResult.insufficient(insufficientDates, availableQuantities, message);
        }
    }

    /**
     * 库存检查结果类
     */
    public static class InventoryCheckResult {
        private final boolean success;
        private final boolean available;
        private final List<String> dates;
        private final Map<String, Integer> quantities;
        private final String message;

        private InventoryCheckResult(boolean success, boolean available, 
                                   List<String> dates, Map<String, Integer> quantities, 
                                   String message) {
            this.success = success;
            this.available = available;
            this.dates = dates;
            this.quantities = quantities;
            this.message = message;
        }

        public static InventoryCheckResult success(List<String> lockedDates, 
                                                 Map<String, Integer> quantities, String message) {
            return new InventoryCheckResult(true, true, lockedDates, quantities, message);
        }

        public static InventoryCheckResult insufficient(List<String> insufficientDates, 
                                                       Map<String, Integer> quantities, String message) {
            return new InventoryCheckResult(false, false, insufficientDates, quantities, message);
        }

        public static InventoryCheckResult error(String message) {
            return new InventoryCheckResult(false, false, Collections.emptyList(), 
                                          Collections.emptyMap(), message);
        }

        // Getters
        public boolean isSuccess() { return success; }
        public boolean isAvailable() { return available; }
        public List<String> getDates() { return dates; }
        public Map<String, Integer> getQuantities() { return quantities; }
        public String getMessage() { return message; }

        @Override
        public String toString() {
            return "InventoryCheckResult{" +
                    "success=" + success +
                    ", available=" + available +
                    ", dates=" + dates +
                    ", quantities=" + quantities +
                    ", message='" + message + '\'' +
                    '}';
        }
    }
}