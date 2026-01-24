package com.example.baseredis.service;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.springframework.data.redis.core.StringRedisTemplate;

public class RedisLockService {

    private final StringRedisTemplate redisTemplate;

    public RedisLockService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public String acquireLock(String key, Duration ttl) {
        String token = UUID.randomUUID().toString();
        boolean success = Boolean.TRUE.equals(
            redisTemplate.opsForValue().setIfAbsent(namespaced(key), token, ttl));
        return success ? token : null;
    }

    public void releaseLock(String key, String token) {
        String redisKey = namespaced(key);
        String currentToken = redisTemplate.opsForValue().get(redisKey);
        if (token != null && token.equals(currentToken)) {
            redisTemplate.delete(redisKey);
        }
    }

    private String namespaced(String key) {
        return "lock:" + key;
    }
}

