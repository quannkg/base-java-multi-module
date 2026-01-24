package com.example.baseredis.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.util.Assert;

/**
 * Lightweight pub/sub helper wrapping {@link RedisMessageListenerContainer}.
 * Allows modules (e.g. WebSocket) to push notifications through Redis.
 */
public class RedisPubSubService {

    private static final Logger log = LoggerFactory.getLogger(RedisPubSubService.class);

    private final StringRedisTemplate stringRedisTemplate;
    private final RedisMessageListenerContainer listenerContainer;
    private final ObjectMapper objectMapper;
    private final Map<String, ChannelTopic> topics = new ConcurrentHashMap<>();

    public RedisPubSubService(StringRedisTemplate stringRedisTemplate,
                              RedisMessageListenerContainer listenerContainer,
                              ObjectMapper objectMapper) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.listenerContainer = listenerContainer;
        this.objectMapper = objectMapper;
    }

    public void publish(String channel, Object payload) {
        Assert.hasText(channel, "channel must not be blank");
        Assert.notNull(payload, "payload must not be null");
        try {
            String value = objectMapper.writeValueAsString(payload);
            stringRedisTemplate.convertAndSend(channel, value);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Unable to serialize payload for channel " + channel, e);
        }
    }

    public <T> RedisSubscription subscribe(String channel, Class<T> payloadType, Consumer<T> consumer) {
        Assert.hasText(channel, "channel must not be blank");
        Objects.requireNonNull(payloadType, "payloadType is required");
        Objects.requireNonNull(consumer, "consumer is required");

        ChannelTopic topic = topics.computeIfAbsent(channel, ChannelTopic::new);
        MessageListener listener = (Message message, byte[] pattern) -> {
            try {
                T payload = objectMapper.readValue(message.getBody(), payloadType);
                consumer.accept(payload);
            } catch (IOException e) {
                log.error("Failed to deserialize message on channel {}", channel, e);
            }
        };

        listenerContainer.addMessageListener(listener, topic);
        return () -> listenerContainer.removeMessageListener(listener, topic);
    }

    public interface RedisSubscription {
        void cancel();
    }
}
