package com.petlife.life.front.module.shop.module_order.z_inventory.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.petlife.base.handler.BusinessException;
import com.petlife.life.front.module.shop.module_order.domain.entity.ShopOrderItemEntity;
import com.petlife.life.front.module.shop.module_order.mapper.ShopOrderItemMapper;
import com.petlife.life.front.module.shop.module_order.z_inventory.domain.InventoryDeductResult;
import com.petlife.life.front.module.shop.module_order.z_inventory.service.SkuInventoryService;
import com.petlife.life.front.module.shop.module_product.domain.entity.SkuEntity;
import com.petlife.life.front.module.shop.module_product.mapper.SkuMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Files;
import java.util.*;

/**
 * <p>
 * SkuInventoryServiceImpl
 * </p>
 *
 * @author han
 * @Date 2026/4/3 19:46
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class SkuInventoryServiceImpl implements SkuInventoryService {


    private final StringRedisTemplate stringRedisTemplate;
    private final SkuMapper skuMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ShopOrderItemMapper shopOrderItemMapper;

    private static final String INVENTORY_KEY_PREFIX = "sku:inventory:";
    private static final int DEFAULT_LOCK_SECONDS = 300; // 5 分钟

    private static final RedisScript<String> DEDUCT_INVENTORY_SCRIPT;

    static {
        DEDUCT_INVENTORY_SCRIPT = new DefaultRedisScript<>();
        ((DefaultRedisScript<String>) DEDUCT_INVENTORY_SCRIPT).setLocation(new ClassPathResource("deduct_sku_inventory.lua"));
        ((DefaultRedisScript<String>) DEDUCT_INVENTORY_SCRIPT).setResultType(String.class);
    }

    /*
    *  预扣减 SKU 库存
    * */
    @Override
    public InventoryDeductResult deductInventory(Long skuId, int quantity, String orderId, int lockSeconds) {
            // 构建 Redis 键
            String stockKey = buildStockKey(skuId);

        try {
            log.info("开始预扣库存, skuId: {}, quantity: {}, orderId: {}", skuId, quantity, orderId);

            // 检查并初始化 Redis 库存
            Boolean hasKey = stringRedisTemplate.hasKey(stockKey);
            if (Boolean.FALSE.equals(hasKey)) {
                log.info("Redis 中不存在库存记录，从数据库加载：skuId: {}", skuId);
                SkuEntity sku = skuMapper.selectById(skuId);
                if (sku == null) {
                    log.error("SKU 不存在：skuId: {}", skuId);
                    return new InventoryDeductResult(false, false,
                            Collections.singletonMap("message", "SKU 不存在"));
                }
                // 初始化 Redis 库存
                String stockValue = String.valueOf(sku.getStock());
                stringRedisTemplate.opsForValue().set(stockKey, stockValue);
                log.info("初始化 Redis 库存：skuId: {}, stock: {}", skuId, sku.getStock());
            }

            List<String> keys = Collections.singletonList(stockKey);
            List<Object> args = Arrays.asList(
                    String.valueOf(quantity),
                    orderId,
                    String.valueOf(lockSeconds > 0 ? lockSeconds : DEFAULT_LOCK_SECONDS)
            );

            log.debug("执行 Lua 脚本, keys: {}, args: {}", keys, args);

            String result = stringRedisTemplate.execute(
                    DEDUCT_INVENTORY_SCRIPT,
                    keys,
                    args.toArray()
            );

            log.info("Lua 脚本执行结果: {}", result);

            /*if (result == null) {
                log.error("Lua 脚本返回结果为 null, skuId: {}, orderId: {}", skuId, orderId);
                throw new BusinessException("库存操作失败,请重试");
            }*/
            /*// 读取 Lua 脚本
            String luaScript = readLuaScript();
            log.debug("Lua 脚本长度: {}", luaScript.length());

            // 准备参数
            List<String> keys = Collections.singletonList(stockKey);
            List<Object> args = new ArrayList<>();
            args.add(String.valueOf(quantity));
            args.add(orderId);
            args.add(String.valueOf(lockSeconds > 0 ? lockSeconds : DEFAULT_LOCK_SECONDS));

            log.debug("执行 Lua 脚本，keys: {}, args: {}", keys, args);

            // 执行脚本
            RedisScript<String> redisScript = RedisScript.of(luaScript, String.class);

            // 使用 StringRedisSerializer 避免 JSON 序列化问题
            String result = redisTemplate.execute(
                    redisScript,
                    new StringRedisSerializer(),  // key 序列化器
                    new StringRedisSerializer(),  // value/result 序列化器
                    keys,
                    args.toArray()
            );
            log.debug("Lua 脚本执行结果: {}", result);*/


            // 解析结果
            Map<String, Object> resultMap = parseLuaResult(result);

            if (Boolean.TRUE.equals(resultMap.get("success"))) {
                // 同步更新数据库的锁定库存
                updateDatabaseLockStock(skuId, quantity, orderId);
                log.info("SKU 库存预扣成功，skuId: {}, orderId: {}, quantity: {}", skuId, orderId, quantity);
                return new InventoryDeductResult(true, true, resultMap);
            } else {
                log.warn("SKU 库存预扣失败，skuId: {}, orderId: {}, reason: {}", skuId, orderId, resultMap.get("message"));
                return new InventoryDeductResult(false, Boolean.TRUE.equals(resultMap.get("available")), resultMap);
            }

        } catch (Exception e) {
            log.error("SKU 库存预扣异常，skuId: {}, orderId: {}", skuId, orderId, e);
            throw new BusinessException("库存操作失败，请重试");
        }
    }

    /*
     * 更新数据库锁定库存
     * */
    private void updateDatabaseLockStock(Long skuId, int quantity, String orderId) {
        try {
            // 使用 SQL 直接更新，保证原子性：stock -= quantity, lock_stock += quantity
            int affectedRows = skuMapper.deductStockAndAddLock(skuId, quantity);

            if (affectedRows > 0) {
                log.info("数据库库存预扣成功，skuId: {}, orderId: {}, quantity: {}", skuId, orderId, quantity);
            } else {
                log.error("数据库库存预扣失败，可能库存不足，skuId: {}, orderId: {}, quantity: {}", skuId, orderId, quantity);
                throw new BusinessException("数据库库存不足");
            }
        } catch (Exception e) {
            log.error("更新数据库锁定库存失败，skuId: {}, orderId: {}", skuId, orderId, e);
            throw new BusinessException("数据库库存更新失败");
        }
    }

    /*
    *  确认库存扣减
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmInventoryDeduction(Long skuId, String orderId) {
        try {
            // 查询订单项获取数量
            ShopOrderItemEntity orderItem = shopOrderItemMapper.selectOne(
                    new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.petlife.life.front.module.shop.module_order.domain.entity.ShopOrderItemEntity>()
                            .eq("order_sn", orderId)
                            .eq("sku_id", skuId)
                            .last("LIMIT 1")
            );

            if (orderItem == null) {
                log.warn("订单项不存在，无法确认库存扣减，orderId: {}, skuId: {}", orderId, skuId);
                return;
            }

            Integer quantity = orderItem.getQuantity();

            // 删除Redis锁定记录
            String lockKey = "order:lock:" + orderId + ":sku:" + skuId;
            Boolean deleted = stringRedisTemplate.delete(lockKey);

            if (Boolean.TRUE.equals(deleted)) {
                log.debug("Redis锁定记录已删除，orderId: {}, skuId: {}", orderId, skuId);
            }

            // 更新数据库库存：减少锁定库存，增加销量
            confirmDatabaseInventory(skuId, quantity);
            log.info("SKU 库存扣减确认成功，skuId: {}, orderId: {}, quantity: {}", skuId, orderId, quantity);

        } catch (Exception e) {
            log.error("确认库存扣减失败，skuId: {}, orderId: {}", skuId, orderId, e);
            throw new BusinessException("库存确认失败");
        }
    }

    /*
     * 确认数据库库存扣减
     * */
    private void confirmDatabaseInventory(Long skuId, Integer quantity) {
        try {
            // lock_stock -= quantity, sales += quantity
            int affectedRows = skuMapper.confirmStockDeduction(skuId, quantity);
            if (affectedRows > 0) {
                log.info("数据库库存确认扣减成功，skuId: {}, quantity: {}", skuId, quantity);
            } else {
                log.warn("数据库库存确认扣减失败，skuId: {}, quantity: {}", skuId, quantity);
            }
        } catch (Exception e) {
            log.error("确认数据库库存扣减失败，skuId: {}, quantity: {}", skuId, quantity, e);
            throw new BusinessException("库存确认失败");
        }
    }

    /*
    *  释放锁定库存
    * */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW,rollbackFor = Exception.class)
    public void releaseLockedInventory(Long skuId, String orderId) {
        try {
            // 查询订单项获取数量
            ShopOrderItemEntity orderItem = shopOrderItemMapper.selectOne(
                    new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ShopOrderItemEntity>()
                            .eq("order_sn", orderId)
                            .eq("sku_id", skuId)
                            .last("LIMIT 1")
            );

            if (orderItem == null) {
                log.warn("订单项不存在，无法释放库存，orderId: {}, skuId: {}", orderId, skuId);
                return;
            }

            Integer quantity = orderItem.getQuantity();
            log.info("开始释放库存，orderId: {}, skuId: {}, quantity: {}", orderId, skuId, quantity);

            // 恢复Redis库存
            String stockKey = buildStockKey(skuId);
            stringRedisTemplate.opsForValue().increment(stockKey, quantity);
            log.info("Redis库存已恢复，orderId: {}, skuId: {}, quantity: {}", orderId, skuId, quantity);

            // 恢复数据库锁定库存（按数量释放）
            releaseDatabaseLockStock(skuId, quantity, orderId);

            // 删除Redis锁定记录
            String lockKey = "order:lock:" + orderId;
            stringRedisTemplate.delete(lockKey);
            log.info("Redis锁定记录已删除，orderId: {}", orderId);

            log.info("库存释放成功，orderId: {}, skuId: {}, quantity: {}", orderId, skuId, quantity);

        } catch (Exception e) {
            log.error("释放锁定库存失败，orderId: {}", orderId, e);
            throw new BusinessException("库存释放失败");
        }
    }

    /*
     * 释放数据库锁定库存
     * */
    private void releaseDatabaseLockStock(Long skuId,Integer quantity, String orderId) {
        try {
            // lock_stock -= quantity, stock += quantity
            int affectedRows = skuMapper.releaseLockStock(skuId, quantity);
            if (affectedRows > 0) {
                log.info("数据库锁定库存已释放，skuId: {}, orderId: {}, quantity: {}", skuId, orderId, quantity);
            } else {
                log.warn("数据库锁定库存释放失败，skuId: {}, orderId: {}, quantity: {}", skuId, orderId, quantity);
            }
        } catch (Exception e) {
            log.error("释放数据库锁定库存失败，skuId: {}, orderId: {}, quantity: {}", skuId, orderId, quantity, e);
            throw new BusinessException("库存释放失败");
        }
    }

    /*
    * 恢复库存
    * */
    @Override
    public void restoreInventory(Long skuId, int quantity) {
        try {
            String stockKey = buildStockKey(skuId);
            stringRedisTemplate.opsForValue().increment(stockKey, quantity);
            log.info("库存恢复成功，skuId: {}, quantity: {}", skuId, quantity);
        } catch (Exception e) {
            log.error("库存恢复失败，skuId: {}, quantity: {}", skuId, quantity, e);
            throw new BusinessException("库存恢复失败");
        }
    }

    /*
    *  构建库存键
    * */
    private String buildStockKey(Long skuId) {
        return INVENTORY_KEY_PREFIX + skuId;
    }

    /*
    * 读取 Lua 脚本
    * */
    private String readLuaScript() {
        try {
            ClassPathResource resource = new ClassPathResource("deduct_sku_inventory.lua");
            return Files.readString(resource.getFile().toPath());
        } catch (Exception e) {
            throw new BusinessException("系统配置错误");
        }
    }

    /*
    * 解析 Lua 脚本结果
    * */
    @SuppressWarnings("unchecked")
    private Map<String, Object> parseLuaResult(Object result) {
        Map<String, Object> resultMap = new HashMap<>();

        if (result == null) {
            log.warn("Lua 脚本返回结果为 null");
            return Collections.singletonMap("message", "脚本执行失败");
        }

        // 如果结果是字符串，尝试解析自定义格式
        if (result instanceof String) {
            String resultStr = (String) result;

            // 处理 SUCCESS:originalStock:newStock 格式
            if (resultStr.startsWith("SUCCESS:")) {
                try {
                    String[] parts = resultStr.split(":");
                    if (parts.length == 3) {
                        resultMap.put("success", true);
                        resultMap.put("available", true);
                        resultMap.put("originalStock", Integer.parseInt(parts[1]));
                        resultMap.put("newStock", Integer.parseInt(parts[2]));
                        resultMap.put("message", "库存预扣成功");
                        return resultMap;
                    }
                } catch (Exception e) {
                    log.error("解析 SUCCESS 格式失败：{}", resultStr, e);
                }
            }

            // 处理 FAIL:message 格式
            if (resultStr.startsWith("FAIL:")) {
                String message = resultStr.substring(5);
                resultMap.put("success", false);
                resultMap.put("available", true);
                resultMap.put("message", message);
                return resultMap;
            }

            // 尝试作为 JSON 解析
            try {
                return objectMapper.readValue(resultStr, Map.class);
            } catch (Exception e) {
                log.error("解析结果失败：{}", resultStr, e);
                return Collections.singletonMap("message", "结果解析失败：" + resultStr);
            }
        }

        if (result instanceof List<?> listResult) {
            for (int i = 0; i < listResult.size(); i += 2) {
                if (i + 1 < listResult.size()) {
                    String key = String.valueOf(listResult.get(i));
                    Object value = listResult.get(i + 1);
                    resultMap.put(key, value);
                }
            }
        } else if (result instanceof Map) {
            resultMap.putAll((Map<? extends String, ?>) result);
        }

        return resultMap;
    }

    /*
    * 更新数据库库存
    * */
    private void updateDatabaseInventory(Long skuId, String orderId) {
        // 可选：如果需要将 Redis 扣减结果同步到数据库
        SkuEntity sku = skuMapper.selectById(skuId);
        if (sku != null) {
            // 更新数据库库存
            // 注意：这里需要根据实际业务逻辑调整
            sku.setStock(sku.getStock() - 1);
            int isUpdated = skuMapper.updateById(sku);
            if (isUpdated > 0) {
                log.info("同步库存到数据库成功，skuId: {}, orderId: {}", skuId, orderId);
            } else {
                log.warn("同步库存到数据库失败，skuId: {}, orderId: {}", skuId, orderId);
            }
        }
    }

}
