package com.example.baserabbit.service;

import com.example.baserabbit.config.RabbitProperties;
import java.util.Map;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.support.CorrelationData;
import org.springframework.amqp.support.PostProcessor;
import org.springframework.util.Assert;

public class EventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final RabbitProperties properties;

    public EventPublisher(RabbitTemplate rabbitTemplate, RabbitProperties properties) {
        this.rabbitTemplate = rabbitTemplate;
        this.properties = properties;
    }

    public void publish(Object payload) {
        publish(properties.getExchange(), properties.getRoutingKey(), payload);
    }

    public void publish(String exchange, String routingKey, Object payload) {
        publish(exchange, routingKey, payload, Map.of());
    }

    public void publish(Object payload, Map<String, Object> headers) {
        publish(properties.getExchange(), properties.getRoutingKey(), payload, headers);
    }

    public void publish(String exchange, String routingKey, Object payload, Map<String, Object> headers) {
        Assert.notNull(payload, "payload must not be null");
        rabbitTemplate.convertAndSend(exchange, routingKey, payload, message -> {
            headers.forEach((k, v) -> message.getMessageProperties().setHeader(k, v));
            return message;
        }, new CorrelationData());
    }
}
