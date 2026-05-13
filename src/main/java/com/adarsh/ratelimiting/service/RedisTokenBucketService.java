package com.adarsh.ratelimiting.service;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import com.adarsh.ratelimiting.config.RateLimiterProperties;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.Jedis;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RedisTokenBucketService {

    private final JedisPool jedisPool;
    private final RateLimiterProperties properties;

    private static final String TOKENS_KEY_PREFIX      = "rate_limiter:tokens:";
    private static final String LAST_REFILL_KEY_PREFIX = "rate_limiter:last_refill:";

    private static final String RATE_LIMIT_SCRIPT = 
        "local tokens_key = KEYS[1] " +
        "local last_refill_key = KEYS[2] " +
        "local capacity = tonumber(ARGV[1]) " +
        "local refill_rate = tonumber(ARGV[2]) " +
        "local now = tonumber(ARGV[3]) " +
        
        "local last_refill = redis.call('GET', last_refill_key) " +
        "if last_refill == false then " +
        "  redis.call('SET', tokens_key, capacity - 1) " +
        "  redis.call('SET', last_refill_key, now) " +
        "  return capacity - 1 " +
        "end " +
        
        "local elapsed = now - tonumber(last_refill) " +
        "local tokens_to_add = math.floor(elapsed * refill_rate / 1000) " +
        
        "local current_tokens = tonumber(redis.call('GET', tokens_key)) " +
        "if current_tokens == nil then current_tokens = 0 end " +
        
        "if tokens_to_add > 0 then " +
        "  current_tokens = math.min(capacity, current_tokens + tokens_to_add) " +
        "  redis.call('SET', last_refill_key, now) " +
        "end " +
        
        "if current_tokens <= 0 then " +
        "  redis.call('SET', tokens_key, 0) " +
        "  return -1 " +
        "end " +
        
        "local new_tokens = current_tokens - 1 " +
        "redis.call('SET', tokens_key, new_tokens) " +
        "return new_tokens ";
        
    public boolean isAllowed(String clientId) {
        String tokenKey      = TOKENS_KEY_PREFIX + clientId;
        String lastRefillKey = LAST_REFILL_KEY_PREFIX + clientId;

        try (Jedis jedis = jedisPool.getResource()) {

            List<String> keys = Arrays.asList(tokenKey, lastRefillKey);
            List<String> args = Arrays.asList(
                String.valueOf(properties.getCapacity()),
                String.valueOf(properties.getRefillRate()),
                String.valueOf(System.currentTimeMillis())
            );

            // load script each time (kept as original), cast via Number
            Object result = jedis.evalsha(
                jedis.scriptLoad(RATE_LIMIT_SCRIPT),
                keys, args
            );

            // cast via Number instead of direct (Long) cast
            long remaining = ((Number) result).longValue();

            System.out.println("ClientId: " + clientId);
            System.out.println("Tokens after decrement: " + remaining);

            return remaining >= 0;
        }
    }

    public long getCapacity(String clientId) {
        return properties.getCapacity();
    }

    public long getAvailableTokens(String clientId) {
        String tokenKey = TOKENS_KEY_PREFIX + clientId;
        try (Jedis jedis = jedisPool.getResource()) {
            String tokenStr = jedis.get(tokenKey);
            return tokenStr != null ? Long.parseLong(tokenStr) : properties.getCapacity();
        }
    }
}