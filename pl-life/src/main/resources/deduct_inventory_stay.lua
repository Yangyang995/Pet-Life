-- 酒店房间库存扣减Lua脚本（原子操作）
-- 支持连续多天的库存扣减
-- 参数说明：
-- KEYS[1..n]: 需要扣减库存的日期对应的Redis键
-- ARGV[1]: 扣减数量
-- ARGV[2]: 订单ID（用于防止重复扣减）
-- ARGV[3]: 锁定过期时间（秒）

-- 1. 参数验证
if #KEYS == 0 then
    return {err = "参数错误：需要至少一个KEY参数"}
end

if #ARGV < 3 then
    return {err = "参数错误：需要3个ARGV参数"}
end

local quantity = tonumber(ARGV[1])
local orderId = ARGV[2]
local lockExpire = tonumber(ARGV[3])

if quantity == nil or quantity <= 0 then
    return {err = "扣减数量必须为正整数"}
end

-- 2. 检查订单是否已处理（防止重复扣减）
local lockKey = "inventory:lock:" .. orderId
if redis.call('EXISTS', lockKey) == 1 then
    return {err = "订单已处理，请勿重复操作"}
end

-- 3. 检查所有日期的库存是否充足
local insufficientDates = {}
local currentStocks = {}

for i, key in ipairs(KEYS) do
    local currentStock = tonumber(redis.call('GET', key))
    
    if currentStock == nil then
        -- 库存不存在，需要重建
        table.insert(insufficientDates, {key = key, reason = "not_exists"})
        currentStocks[key] = 0
    elseif currentStock < quantity then
        -- 库存不足
        table.insert(insufficientDates, {key = key, reason = "insufficient", current = currentStock})
        currentStocks[key] = currentStock
    else
        currentStocks[key] = currentStock
    end
end

-- 4. 如果有库存不足的情况，直接返回
if #insufficientDates > 0 then
    return {
        success = false,
        available = false,
        insufficientDates = insufficientDates,
        message = "库存不足或不存在"
    }
end

-- 5. 原子操作：扣减所有日期的库存
local deductedStocks = {}

for i, key in ipairs(KEYS) do
    local newStock = currentStocks[key] - quantity
    redis.call('SET', key, newStock)
    table.insert(deductedStocks, {key = key, newStock = newStock})
end

-- 6. 创建锁定记录（防止重复操作）
redis.call('HSET', lockKey, 
    'orderId', orderId,
    'quantity', quantity,
    'keys', table.concat(KEYS, ","),
    'deductedStocks', cjson.encode(deductedStocks),
    'timestamp', tostring(redis.call('TIME')[1])
)
redis.call('EXPIRE', lockKey, lockExpire)

-- 7. 返回成功结果
return {
    success = true,
    available = true,
    deductedStocks = deductedStocks,
    message = "库存扣减成功"
}

-- 辅助函数：检查是否为有效日期键
function isValidDateKey(key)
    -- 这里可以根据实际的键格式进行验证
    -- 示例：hotel:inventory:1001:2001:2024-01-01
    return string.match(key, "^hotel:inventory:%d+:%d+:%d%d%d%d%-%d%d%-%d%d$")
end