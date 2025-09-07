package com.me.statementService.model.config;

import lombok.*;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@ConfigurationProperties(prefix = "spring.rabbitmq.properties")
@Component
public class RabbitMqProperty implements Serializable {
    private String emailQueue;
    private String emailDeadQueue;
    private String emailExchange;
    private String pushQueue;
    private String pushDeadQueue;
    private String pushExchange;
    private String smsQueue;
    private String smsDeadQueue;
    private String smsExchange;
    private String auditLogQueue;
    private String auditLogExchange;
    private String auditLogDeadQueue;
    private String userLastLoginDateQueue;
    private String userLastLoginDateExchange;
    private String userLastLoginDateDeadQueue;
    private String routingKey;
    private String wsTopic;
}
