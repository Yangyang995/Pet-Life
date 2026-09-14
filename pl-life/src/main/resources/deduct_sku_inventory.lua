-- 电商 SKU 库存扣减 Lua 脚本（原子操作）
-- 支持预扣库存和幂等性控制
-- 参数说明：
-- KEYS[1]: SKU 库存 Redis 键
-- ARGV[1]: 扣减数量
-- ARGV[2]: 订单 ID（用于幂等性控制）
-- ARGV[3]: 锁定过期时间（秒）

-- 1. 参数验证
if #KEYS == 0 then
    return  "FAIL:参数错误：需要 KEY 参数"
end

if #ARGV < 3 then
    return "FAIL:参数错误：需要 3 个 ARGV 参数"
end

local quantity = tonumber(ARGV[1])
local orderId = ARGV[2]
local lockExpire = tonumber(ARGV[3])

if quantity == nil or quantity <= 0 then
    return "FAIL:扣减数量必须为正整数"
end

-- 2. 检查订单是否已处理（幂等性控制）
local lockKey = "order:lock:" .. orderId
if redis.call('EXISTS', lockKey) == 1 then
    return "FAIL:订单已处理，请勿重复操作"
end

-- 3. 获取当前库存
local stockKey = KEYS[1]
local currentStock = tonumber(redis.call('GET', stockKey))

if currentStock == nil then
    return  "FAIL:库存记录不存在"
end

if currentStock < quantity then
    return "FAIL:库存不足"
end

-- 4. 扣减库存
local newStock = currentStock - quantity
redis.call('SET', stockKey, newStock)

-- 5. 创建锁定记录（幂等性保证）
redis.call('HSET', lockKey,
        'orderId', orderId,
        'quantity', quantity,
        'stockKey', stockKey,
        'originalStock', currentStock,
        'newStock', newStock,
        'timestamp', tostring(redis.call('TIME')[1])
)
redis.call('EXPIRE', lockKey, lockExpire)

-- 6. 返回成功（使用扁平数组格式）
return "SUCCESS:" .. currentStock .. ":" .. newStock

