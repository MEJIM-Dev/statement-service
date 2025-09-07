package com.me.statementService.config.messaging;

import com.me.statementService.model.config.RabbitMqProperty;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
@RequiredArgsConstructor
public class RabbitConfig {

    private final RabbitMqProperty rabbitMqProperty;

    @Bean
    public DirectExchange emailExchange() {
        return new DirectExchange(rabbitMqProperty.getEmailExchange(), true, false);
    }

    @Bean
    public Queue emailQueue() {
        Map<String, Object> args = new HashMap<>();
        args.put("x-dead-letter-exchange", rabbitMqProperty.getEmailExchange());
        args.put("x-dead-letter-routing-key", rabbitMqProperty.getEmailDeadQueue());
        args.put("x-message-ttl", 5000);
        return new Queue(rabbitMqProperty.getEmailQueue(), true, false, false, args);
    }

    @Bean
    public Queue emailDeadLetterQueue() {
        return new Queue(rabbitMqProperty.getEmailDeadQueue(), true, false, false);
    }

    @Bean
    public Binding emailBinding() {
        return BindingBuilder.bind(emailQueue()).to(emailExchange()).with(rabbitMqProperty.getRoutingKey());
    }

    @Bean
    public Binding emailBindingDeadLetter() {
        return BindingBuilder.bind(emailDeadLetterQueue()).to(emailExchange()).with(rabbitMqProperty.getEmailDeadQueue());
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
