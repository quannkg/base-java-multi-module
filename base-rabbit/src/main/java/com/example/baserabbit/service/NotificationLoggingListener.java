package com.example.baserabbit.service;

import com.example.baserabbit.model.NotificationMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "app.rabbit.notification", name = "log-receiver", havingValue = "true")
public class NotificationLoggingListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationLoggingListener.class);

    @RabbitListener(queues = "${app.rabbit.queue}")
    public void onNotification(NotificationMessage message) {
        log.info("Notification delivered to {} - {}: {}", message.userId(), message.title(), message.message());
    }
}
