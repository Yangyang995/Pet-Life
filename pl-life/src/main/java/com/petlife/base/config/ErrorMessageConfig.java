package com.petlife.base.config;


import com.petlife.base.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.retry.MessageRecoverer;
import org.springframework.amqp.rabbit.retry.RepublishMessageRecoverer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "spring.rabbitmq.listener.simple.retry.enabled", havingValue = "true")
//@RequiredArgsConstructor
@Slf4j
public class ErrorMessageConfig {

    private final EmailService emailService;

    public ErrorMessageConfig(EmailService emailService) {
        this.emailService = emailService;
    }
    @RabbitListener(
            bindings = @QueueBinding(
                    value = @Queue(name = "error.message.queue"),
                    exchange = @Exchange(value = "error.message.exchange"),
                    key = "error"
            )
    )
    public void errorMessageListener(String message){
        //log.error("error.message.queue: {}", message);
        String to = "19900027517@qq.com";
        emailService.sendEmail(to,message);
    }

    @Bean
    public MessageRecoverer republishMessageRecoverer(RabbitTemplate rabbitTemplate){
        return new RepublishMessageRecoverer(rabbitTemplate, "error.message.exchange", "error");
    }
}
