local tokenKey = KEYS[1]
local expectedEmail = ARGV[1]

local storedEmail = redis.call('GET', tokenKey)

if not storedEmail then
    return 0
end

if storedEmail ~= expectedEmail then
    return 0
end

redis.call('DEL', tokenKey)

return 1