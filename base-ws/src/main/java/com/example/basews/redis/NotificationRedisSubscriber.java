package com.example.basews.redis;

import com.example.basews.manager.WebSocketSessionManager;
import com.example.basemodel.constants.NotificationChannels;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationRedisSubscriber implements MessageListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationRedisSubscriber.class);
    public static final String CHANNEL = NotificationChannels.WS_NOTIFY;

    private final WebSocketSessionManager sessionManager;
    private final ObjectMapper objectMapper;

    public NotificationRedisSubscriber(WebSocketSessionManager sessionManager, ObjectMapper objectMapper) {
        this.sessionManager = sessionManager;
        this.objectMapper = objectMapper;
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        try {
            String body = new String(message.getBody(), StandardCharsets.UTF_8);
            NotificationPayload payload = objectMapper.readValue(body, NotificationPayload.class);
            if (payload.userId() == null) {
                log.warn("Received WS notification without userId");
                return;
            }
            sessionManager.sendToUser(payload.userId(), body);
        } catch (IOException e) {
            log.error("Failed to parse notification payload", e);
        }
    }

    public record NotificationPayload(Long userId, String title, String message) {
    }
}
