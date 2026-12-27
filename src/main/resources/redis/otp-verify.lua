local otpKey = KEYS[1]
local verificationLimitKey = KEYS[2]

local submittedHash = ARGV[1]
local maxAttempts = tonumber(ARGV[2])
local maxVerifications = tonumber(ARGV[3])
local rateLimitWindow = tonumber(ARGV[4])

-- Check overall verification rate limit
local verificationCount = tonumber(
    redis.call('GET', verificationLimitKey) or '0'
)

if verificationCount >= maxVerifications then
    return 4
end

-- Increment verification counter
local newCount = redis.call('INCR', verificationLimitKey)

if newCount == 1 then
    redis.call(
        'EXPIRE',
        verificationLimitKey,
        rateLimitWindow
    )
end

-- Retrieve stored OTP hash
local storedHash = redis.call('HGET', otpKey, 'hash')

if not storedHash then
    return 2
end

-- Check incorrect attempts
local attempts = tonumber(
    redis.call('HGET', otpKey, 'attempts') or '0'
)

if attempts >= maxAttempts then
    return 3
end

-- Verify OTP
if storedHash == submittedHash then

    redis.call('DEL', otpKey)

    return 0
end

-- Increment incorrect attempts
local newAttempts = redis.call(
    'HINCRBY',
    otpKey,
    'attempts',
    1
)

if newAttempts >= maxAttempts then
    return 3
end

return 1