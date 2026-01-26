package com.example.baseclient.messaging;

import com.example.baseclient.service.RegistrationMailService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "app.rabbit", name = "listener-enabled", havingValue = "true", matchIfMissing = true)
public class RegistrationMailListener {

    private final RegistrationMailService mailService;

    public RegistrationMailListener(RegistrationMailService mailService) {
        this.mailService = mailService;
    }

    @RabbitListener(queues = "${app.rabbit.queue}")
    public void handleRegistrationOtp(RegistrationMailPayload payload) {
        mailService.sendRegistrationOtp(payload);
    }
}
