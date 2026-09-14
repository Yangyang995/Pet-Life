-- 库存重建Lua脚本
-- 当Redis中库存数据不存在时，从数据库重建
-- 参数说明：
-- KEYS[1]: 需要重建的Redis键
-- ARGV[1]: 酒店ID
-- ARGV[2]: 房型ID
-- ARGV[3]: 日期（格式：yyyy-MM-dd）
-- ARGV[4]: 默认库存数量（当数据库中也查不到时使用）

-- 1. 参数验证
if #KEYS ~= 1 then
    return {err = "参数错误：需要1个KEY参数"}
end

if #ARGV < 4 then
    return {err = "参数错误：需要4个ARGV参数"}
end

local hotelId = ARGV[1]
local roomTypeId = ARGV[2]
local dateStr = ARGV[3]
local defaultStock = tonumber(ARGV[4])

if defaultStock == nil or defaultStock < 0 then
    defaultStock = 10  -- 默认库存
end

-- 2. 检查键是否已存在（防止并发重建）
local currentStock = tonumber(redis.call('GET', KEYS[1]))
if currentStock ~= nil then
    return {
        success = true,
        exists = true,
        stock = currentStock,
        source = "redis",
        message = "库存已存在"
    }
end

-- 3. 设置重建锁（防止多个请求同时重建）
local rebuildLockKey = KEYS[1] .. ":rebuild:lock"
local lockAcquired = redis.call('SET', rebuildLockKey, "1", 'NX', 'EX', 30)  -- 30秒锁

if not lockAcquired then
    -- 其他请求正在重建，等待并重试
    return {
        success = false,
        exists = false,
        message = "其他请求正在重建库存，请稍后重试"
    }
end

-- 4. 重建库存逻辑
-- 注意：这里无法直接查询数据库，需要外部调用
-- 这里返回一个标记，让Java代码去查询数据库并设置库存

-- 5. 返回重建标记
redis.call('DEL', rebuildLockKey)  -- 释放锁

return {
    success = true,
    exists = false,
    needRebuild = true,
    hotelId = hotelId,
    roomTypeId = roomTypeId,
    date = dateStr,
    defaultStock = defaultStock,
    message = "需要从数据库重建库存"
}

-- 辅助函数：验证日期格式
function isValidDate(dateStr)
    local year, month, day = string.match(dateStr, "(%d%d%d%d)%-(%d%d)%-(%d%d)")
    if not year then return false end
    
    year = tonumber(year); month = tonumber(month); day = tonumber(day)
    
    if month < 1 or month > 12 then return false end
    if day < 1 or day > 31 then return false end
    
    -- 简单月份天数验证
    local daysInMonth = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31}
    if isLeapYear(year) then daysInMonth[2] = 29 end
    
    return day <= daysInMonth[month]
end

-- 辅助函数：判断闰年
function isLeapYear(year)
    return (year % 4 == 0 and year % 100 ~= 0) or (year % 400 == 0)
end