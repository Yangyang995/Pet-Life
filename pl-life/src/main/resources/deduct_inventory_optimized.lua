-- 优化的库存扣减Lua脚本
-- 支持原子操作和库存重建
-- 参数说明：
-- KEYS[1..n]: 需要扣减库存的日期对应的Redis键
-- ARGV[1]: 扣减数量
-- ARGV[2]: 订单ID（用于防止重复扣减）
-- ARGV[3]: 锁定过期时间（秒）

-- 1. 检查订单是否已处理（防止重复扣减）
local lockKey = "inventory:lock:" .. ARGV[2]
if redis.call('EXISTS', lockKey) == 1 then
    return {"error", "订单已处理，请勿重复操作"}
end

-- 2. 检查所有日期的库存是否充足
local insufficientDates = {}
local currentStocks = {}
local needRebuild = false

for i, key in ipairs(KEYS) do
    local currentStock = tonumber(redis.call('GET', key))
    
    if currentStock == nil then
        -- 库存不存在，需要重建
        table.insert(insufficientDates, {key = key, reason = "not_exists"})
        currentStocks[key] = nil
        needRebuild = true
    elseif currentStock < tonumber(ARGV[1]) then
        -- 库存不足
        table.insert(insufficientDates, {key = key, reason = "insufficient", current = currentStock})
        currentStocks[key] = currentStock
    else
        currentStocks[key] = currentStock
    end
end

-- 3. 如果有库存不存在的情况，返回需要重建
if needRebuild then
    return {"need_rebuild", "库存数据不存在，需要重建", insufficientDates}
end

-- 4. 如果有库存不足的情况，直接返回
if #insufficientDates > 0 then
    return {"insufficient", "库存不足", insufficientDates}
end

-- 5. 原子操作：扣减所有日期的库存
local deductedStocks = {}

for i, key in ipairs(KEYS) do
    local newStock = currentStocks[key] - tonumber(ARGV[1])
    redis.call('SET', key, newStock)
    table.insert(deductedStocks, {key = key, oldStock = currentStocks[key], newStock = newStock})
end

-- 6. 创建锁定记录（防止重复操作）
redis.call('HSET', lockKey, 
    'orderId', ARGV[2],
    'quantity', ARGV[1],
    'keys', table.concat(KEYS, ","),
    'timestamp', tostring(redis.call('TIME')[1])
)
redis.call('EXPIRE', lockKey, tonumber(ARGV[3]))

-- 7. 返回成功结果
return {"success", "库存扣减成功", deductedStocks}