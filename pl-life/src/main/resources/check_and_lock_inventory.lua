---@diagnostic disable: undefined-global
-- 检查并锁定酒店房间库存的Lua脚本（原子操作）
-- 参数说明：
-- KEYS[1]: Redis键前缀 (hotel:inv:avail:{hotelId}:{roomTypeId})
-- ARGV[1]: 入住日期 (格式: yyyy-MM-dd)
-- ARGV[2]: 退房日期 (格式: yyyy-MM-dd)
-- ARGV[3]: 下单数量
-- ARGV[4]: 订单ID（用于锁定库存）

-- 1. 参数验证
if #KEYS ~= 1 then
    return {err = "参数错误：需要1个KEY参数"}
end

if #ARGV ~= 4 then
    return {err = "参数错误：需要4个ARGV参数"}
end

local keyPrefix = KEYS[1]
local checkInDate = ARGV[1]
local checkOutDate = ARGV[2]
local orderQuantity = tonumber(ARGV[3])
local orderId = ARGV[4]

if orderQuantity == nil or orderQuantity <= 0 then
    return {err = "下单数量必须为正整数"}
end

-- 2. 生成需要检查的日期范围
local datesToCheck = generateDateRange(checkInDate, checkOutDate)
if not datesToCheck then
    return {err = "日期格式错误或日期范围无效"}
end

-- 3. 检查库存是否充足（只读检查）
local insufficientDates = {}
local availableQuantities = {}

for i, date in ipairs(datesToCheck) do
    local fieldKey = date
    local currentStock = tonumber(redis.call('HGET', keyPrefix, fieldKey))
    
    if currentStock == nil then
        table.insert(insufficientDates, date)
        availableQuantities[date] = 0
    elseif currentStock < orderQuantity then
        table.insert(insufficientDates, date)
        availableQuantities[date] = currentStock
    else
        availableQuantities[date] = currentStock
    end
end

-- 4. 如果有库存不足的日期，直接返回
if #insufficientDates > 0 then
    return {
        success = false,
        available = false,
        insufficientDates = insufficientDates,
        availableQuantities = availableQuantities,
        message = "库存不足，以下日期库存不足：" .. table.concat(insufficientDates, ", ")
    }
end

-- 5. 库存充足，执行锁定操作
local lockKey = keyPrefix .. ":lock:" .. orderId
local lockedDates = {}

-- 检查是否已经锁定过（防止重复锁定）
if redis.call('EXISTS', lockKey) == 1 then
    return {
        success = false,
        available = false,
        message = "订单已锁定库存，请勿重复操作"
    }
end

-- 6. 原子操作：扣减库存并记录锁定信息
for i, date in ipairs(datesToCheck) do
    local fieldKey = date
    local newStock = availableQuantities[date] - orderQuantity
    
    -- 更新库存
    redis.call('HSET', keyPrefix, fieldKey, newStock)
    
    -- 记录锁定信息
    table.insert(lockedDates, date)
end

-- 7. 保存锁定记录（设置过期时间，防止死锁）
redis.call('HSET', lockKey, 'orderId', orderId)
redis.call('HSET', lockKey, 'hotelId', string.match(keyPrefix, "hotel:inv:avail:(%d+)"))
redis.call('HSET', lockKey, 'roomTypeId', string.match(keyPrefix, ":(%d+)$"))
redis.call('HSET', lockKey, 'quantity', orderQuantity)
redis.call('HSET', lockKey, 'checkInDate', checkInDate)
redis.call('HSET', lockKey, 'checkOutDate', checkOutDate)
redis.call('HSET', lockKey, 'lockedDates', table.concat(lockedDates, ","))
redis.call('EXPIRE', lockKey, 1800)  -- 30分钟过期

-- 8. 返回成功结果
return {
    success = true,
    available = true,
    lockedDates = lockedDates,
    availableQuantities = availableQuantities,
    message = "库存锁定成功"
}

-- 生成日期范围函数
function generateDateRange(startDate, endDate)
    local dates = {}
    
    -- 解析开始日期
    local startYear, startMonth, startDay = string.match(startDate, "(%d+)-(%d+)-(%d+)")
    if not startYear then return nil end
    
    -- 解析结束日期
    local endYear, endMonth, endDay = string.match(endDate, "(%d+)-(%d+)-(%d+)")
    if not endYear then return nil end
    
    -- 转换为数字
    startYear = tonumber(startYear); startMonth = tonumber(startMonth); startDay = tonumber(startDay)
    endYear = tonumber(endYear); endMonth = tonumber(endMonth); endDay = tonumber(endDay)
    
    -- 验证日期有效性
    if not isValidDate(startYear, startMonth, startDay) or not isValidDate(endYear, endMonth, endDay) then
        return nil
    end
    
    -- 生成日期范围
    local currentDate = {year = startYear, month = startMonth, day = startDay}
    
    while isDateBefore(currentDate, {year = endYear, month = endMonth, day = endDay}) do
        table.insert(dates, string.format("%04d-%02d-%02d", currentDate.year, currentDate.month, currentDate.day))
        incrementDate(currentDate)
    end
    
    return dates
end

-- 日期比较函数
function isDateBefore(date1, date2)
    if date1.year < date2.year then return true end
    if date1.year > date2.year then return false end
    if date1.month < date2.month then return true end
    if date1.month > date2.month then return false end
    return date1.day < date2.day
end

-- 日期递增函数
function incrementDate(date)
    local daysInMonth = {
        31, 28, 31, 30, 31, 30, 
        31, 31, 30, 31, 30, 31
    }
    
    -- 处理闰年
    if isLeapYear(date.year) then
        daysInMonth[2] = 29
    end
    
    date.day = date.day + 1
    
    if date.day > daysInMonth[date.month] then
        date.day = 1
        date.month = date.month + 1
        
        if date.month > 12 then
            date.month = 1
            date.year = date.year + 1
        end
    end
end

-- 判断是否为闰年
function isLeapYear(year)
    return (year % 4 == 0 and year % 100 ~= 0) or (year % 400 == 0)
end

-- 验证日期有效性
function isValidDate(year, month, day)
    if month < 1 or month > 12 then return false end
    
    local daysInMonth = {
        31, 28, 31, 30, 31, 30, 
        31, 31, 30, 31, 30, 31
    }
    
    if isLeapYear(year) then
        daysInMonth[2] = 29
    end
    
    return day >= 1 and day <= daysInMonth[month]
end