package com.petlife.life.front.module.payment.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 支付异步处理：交换机 + 旅游订单支付队列
 */
@Configuration
public class PaymentRabbitConfig {

    public static final String EXCHANGE = "pet.payment.direct";
    public static final String TRAVEL_ORDER_QUEUE = "pet.payment.travel.order";
    public static final String TRAVEL_ORDER_ROUTING = "payment.travel.order";

    @Bean
    public DirectExchange paymentDirectExchange() {
        return new DirectExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue travelOrderPaymentQueue() {
        return QueueBuilder.durable(TRAVEL_ORDER_QUEUE).build();
    }

    @Bean
    public Binding travelOrderPaymentBinding() {
        return BindingBuilder.bind(travelOrderPaymentQueue())
                .to(paymentDirectExchange())
                .with(TRAVEL_ORDER_ROUTING);
    }
}
