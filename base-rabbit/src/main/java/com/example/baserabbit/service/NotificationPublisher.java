package com.example.baserabbit.service;

import com.example.baserabbit.model.NotificationMessage;
import java.util.Map;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "app.rabbit.notification", name = "enabled", havingValue = "true")
public class NotificationPublisher {

    private static final String DEFAULT_HEADER = "x-notification-type";

    private final EventPublisher eventPublisher;

    public NotificationPublisher(EventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    public void sendUserNotification(Long userId, String title, String message) {
        sendNotification(new NotificationMessage(userId, title, message, Map.of(), null));
    }

    public void sendNotification(NotificationMessage message) {
        eventPublisher.publish(message, Map.of(DEFAULT_HEADER, "USER"));
    }
}
