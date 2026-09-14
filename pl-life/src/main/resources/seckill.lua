-- 1.参数列表
-- 1.1.优惠券id
local couponId = ARGV[1]
-- 1.2.用户id
local userId = ARGV[2]

-- 2.数据key
-- 2.1.优惠券库存key
local stockKey = "foster:coupon:"..couponId
-- 2.2.优惠券订单key
local orderKey = "foster:order:"..couponId

-- 3.脚本业务
-- 3.1.判断库存是否充足
if(tonumber(redis.call("get", stockKey)) <= 0) then
    -- 库存不足，返回1
    return 1
end
-- 3.2.判断用户是否已经秒杀过
if(redis.call("sismember", orderKey, userId) == 1) then
    -- 用户已经秒杀过，返回2
    return 2
end
-- 3.3.库存充足，用户未秒杀过，执行秒杀操作
-- 3.3.1.库存减一
redis.call("incrby", stockKey, -1)
-- 3.3.2.将用户id添加到订单集合中
redis.call("sadd", orderKey, userId)
-- 3.3.3.返回0，代表秒杀成功
return 0
