package com.example.baseredis.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.Optional;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.util.Assert;

public class RedisJsonService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    public RedisJsonService(RedisTemplate<String, Object> redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public <T> void setJson(String key, T value, Duration ttl) {
        Assert.hasText(key, "key must not be blank");
        ValueOperations<String, Object> ops = redisTemplate.opsForValue();
        if (ttl != null) {
            ops.set(key, value, ttl);
        } else {
            ops.set(key, value);
        }
    }

    public <T> Optional<T> getJson(String key, Class<T> type) {
        Assert.hasText(key, "key must not be blank");
        Object raw = redisTemplate.opsForValue().get(key);
        if (raw == null) {
            return Optional.empty();
        }
        if (type.isInstance(raw)) {
            return Optional.of(type.cast(raw));
        }
        try {
            byte[] data = objectMapper.writeValueAsBytes(raw);
            return Optional.of(objectMapper.readValue(data, type));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to convert cached object to " + type.getSimpleName(), e);
        }
    }

    public void delete(String key) {
        redisTemplate.delete(key);
    }
}

