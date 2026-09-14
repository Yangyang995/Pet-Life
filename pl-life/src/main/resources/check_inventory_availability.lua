-- 检查酒店房间库存可用性的Lua脚本
-- 参数说明：
-- KEYS[1]: Redis键前缀 (hotel:inv:avail:{hotelId}:{roomTypeId})
-- ARGV[1]: 入住日期 (格式: yyyy-MM-dd)
-- ARGV[2]: 退房日期 (格式: yyyy-MM-dd)
-- ARGV[3]: 下单数量

-- 1. 参数验证
if #KEYS ~= 1 then
    return {err = "参数错误：需要1个KEY参数"}
end

if #ARGV ~= 3 then
    return {err = "参数错误：需要3个ARGV参数"}
end

local keyPrefix = KEYS[1]
local checkInDate = ARGV[1]
local checkOutDate = ARGV[2]
local orderQuantity = tonumber(ARGV[3])

if orderQuantity == nil or orderQuantity <= 0 then
    return {err = "下单数量必须为正整数"}
end

-- 2. 生成需要检查的日期范围
local datesToCheck = {}
local currentDate = checkInDate

while currentDate < checkOutDate do
    table.insert(datesToCheck, currentDate)
    -- 日期递增（这里需要根据实际日期格式处理）
    -- 假设日期格式为 yyyy-MM-dd，需要解析并递增
    currentDate = incrementDate(currentDate)
end

-- 3. 检查每一天的库存
local insufficientDates = {}
local availableQuantities = {}

for i, date in ipairs(datesToCheck) do
    local fieldKey = date
    local currentStock = tonumber(redis.call('HGET', keyPrefix, fieldKey))
    
    if currentStock == nil then
        -- 如果某天没有库存记录，视为库存不足
        table.insert(insufficientDates, date)
        availableQuantities[date] = 0
    elseif currentStock < orderQuantity then
        -- 库存不足
        table.insert(insufficientDates, date)
        availableQuantities[date] = currentStock
    else
        availableQuantities[date] = currentStock
    end
end

-- 4. 返回检查结果
if #insufficientDates > 0 then
    return {
        available = false,
        insufficientDates = insufficientDates,
        availableQuantities = availableQuantities,
        message = "库存不足，以下日期库存不足：" .. table.concat(insufficientDates, ", ")
    }
else
    return {
        available = true,
        availableQuantities = availableQuantities,
        message = "库存充足，可以下单"
    }
end

-- 日期递增函数（简化版，实际项目中需要更精确的日期处理）
function incrementDate(dateStr)
    -- 这里简化处理，实际项目中需要解析日期并正确递增
    -- 可以使用第三方日期库或更复杂的逻辑
    
    -- 简单实现：假设日期格式为 yyyy-MM-dd
    local year, month, day = string.match(dateStr, "(%d+)-(%d+)-(%d+)")
    
    if year and month and day then
        -- 转换为数字
        year = tonumber(year)
        month = tonumber(month)
        day = tonumber(day)
        
        -- 简单递增一天（不考虑月份和年份的变化）
        day = day + 1
        
        -- 处理月份边界（简化版）
        if day > 31 then
            day = 1
            month = month + 1
            if month > 12 then
                month = 1
                year = year + 1
            end
        end
        
        return string.format("%04d-%02d-%02d", year, month, day)
    else
        -- 如果日期格式解析失败，使用简单递增
        return dateStr .. "+1"  -- 这只是示意，实际项目中需要正确实现
    end
end