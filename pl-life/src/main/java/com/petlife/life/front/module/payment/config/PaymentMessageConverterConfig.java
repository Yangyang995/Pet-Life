package com.petlife.life.front.module.payment.config;

import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Rabbit 使用 JSON 序列化 {@link com.petlife.life.front.module.payment.message.TravelOrderPaymentMessage}
 */
@Configuration
public class PaymentMessageConverterConfig {

    @Bean
    public MessageConverter rabbitJsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
