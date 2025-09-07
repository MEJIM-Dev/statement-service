package com.me.statementService.config.messaging;

import com.me.statementService.model.config.RabbitMqProperty;
import com.me.statementService.model.request.MailRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class CustomRabbitProducer {

    private final AmqpTemplate rabbitTemplate;

    private final RabbitMqProperty rabbitMqProperty;

    public void sendEmail(MailRequest model) {
        log.info("Sending email message...");
        rabbitTemplate.convertAndSend(rabbitMqProperty.getEmailExchange(), rabbitMqProperty.getRoutingKey(), model);
        log.info("email notification sent!!");
    }

}
