local otpKey = KEYS[1]
local cooldownKey = KEYS[2]
local emailLimitKey = KEYS[3]
local ipLimitKey = KEYS[4]

local otpHash = ARGV[1]
local otpTtl = tonumber(ARGV[2])
local cooldownTtl = tonumber(ARGV[3])
local maxEmailSends = tonumber(ARGV[4])
local maxIpSends = tonumber(ARGV[5])
local rateLimitWindow = tonumber(ARGV[6])

-- Check resend cooldown
if redis.call('EXISTS', cooldownKey) == 1 then
    return 1
end

-- Check email rate limit
local emailCount = tonumber(
    redis.call('GET', emailLimitKey) or '0'
)

if emailCount >= maxEmailSends then
    return 2
end

-- Check IP rate limit
local ipCount = tonumber(
    redis.call('GET', ipLimitKey) or '0'
)

if ipCount >= maxIpSends then
    return 3
end

-- Increment email counter
local newEmailCount = redis.call('INCR', emailLimitKey)

if newEmailCount == 1 then
    redis.call('EXPIRE', emailLimitKey, rateLimitWindow)
end

-- Increment IP counter
local newIpCount = redis.call('INCR', ipLimitKey)

if newIpCount == 1 then
    redis.call('EXPIRE', ipLimitKey, rateLimitWindow)
end

-- Store OTP hash and reset attempts
redis.call(
    'HSET',
    otpKey,
    'hash', otpHash,
    'attempts', 0
)

redis.call('EXPIRE', otpKey, otpTtl)

-- Set resend cooldown
redis.call('SET', cooldownKey, '1', 'EX', cooldownTtl)

return 0