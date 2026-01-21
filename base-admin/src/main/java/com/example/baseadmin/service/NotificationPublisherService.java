package com.example.baseadmin.service;

import com.example.basemodel.constants.NotificationChannels;
import com.example.basemodel.exception.BusinessException;
import com.example.basemodel.exception.ErrorCode;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class NotificationPublisherService {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public NotificationPublisherService(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public void sendToUser(Long userId, String title, String message) {
        try {
            var payload = objectMapper.writeValueAsString(new NotificationPayload(userId, title, message));
            redisTemplate.convertAndSend(NotificationChannels.WS_NOTIFY, payload);
        } catch (JsonProcessingException e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "Failed to serialize notification payload", e);
        }
    }

    private record NotificationPayload(Long userId, String title, String message) {
    }
}

