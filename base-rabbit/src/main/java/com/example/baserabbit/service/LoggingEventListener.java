package com.example.baserabbit.service;

import com.example.baserabbit.config.RabbitProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "app.rabbit", name = "listener-enabled", havingValue = "true")
public class LoggingEventListener {

    private static final Logger log = LoggerFactory.getLogger(LoggingEventListener.class);
    private final RabbitProperties properties;

    public LoggingEventListener(RabbitProperties properties) {
        this.properties = properties;
    }

    @RabbitListener(queues = "${app.rabbit.queue}")
    public void onMessage(Object payload) {
        log.info("Rabbit event received on {}: {}", properties.getQueue(), payload);
    }
}
