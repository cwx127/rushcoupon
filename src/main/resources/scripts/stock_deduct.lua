-- 扣减库存 Lua 脚本
-- KEYS[1] = 库存 key
-- 返回值：1 表示成功，0 表示库存不足，-1 表示库存不存在

local stock = redis.call('GET', KEYS[1])
if stock == false then
    return -1
end

local stockNum = tonumber(stock)
if stockNum <= 0 then
    return 0
end

redis.call('DECR', KEYS[1])
return 1