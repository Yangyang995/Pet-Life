package com.petlife.life.front.module.shop.module_order.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


/**
 * <p>
 * OrderRabbitMQConfig
 * </p>
 * 订单相关 RabbitMQ 配置
 * @author han
 * @Date 2026/4/5 08:42
 */
@Configuration
public class OrderRabbitMQConfig {

    // ========== 支付成功队列 ==========
    public static final String PAYMENT_SUCCESS_EXCHANGE = "order.payment.success.exchange";
    public static final String PAYMENT_SUCCESS_QUEUE = "order.payment.success.queue";
    public static final String PAYMENT_SUCCESS_ROUTING_KEY = "order.payment.success";

    // ========== 库存扣减队列 ==========
    public static final String INVENTORY_DEDUCT_EXCHANGE = "order.inventory.deduct.exchange";
    public static final String INVENTORY_DEDUCT_QUEUE = "order.inventory.deduct.queue";
    public static final String INVENTORY_DEDUCT_ROUTING_KEY = "order.inventory.deduct";

    // ========== 站内信通知队列 ==========
    public static final String MESSAGE_NOTIFY_EXCHANGE = "order.message.notify.exchange";
    public static final String MESSAGE_NOTIFY_QUEUE = "order.message.notify.queue";
    public static final String MESSAGE_NOTIFY_ROUTING_KEY = "order.message.notify";

    /**
     * 支付成功交换机（Topic类型）
     */
    @Bean
    public TopicExchange paymentSuccessExchange() {
        return new TopicExchange(PAYMENT_SUCCESS_EXCHANGE, true, false);
    }

    /**
     * 支付成功队列
     */
    @Bean
    public Queue paymentSuccessQueue() {
        return QueueBuilder.durable(PAYMENT_SUCCESS_QUEUE).build();
    }

    /**
     * 绑定支付成功队列到交换机
     */
    @Bean
    public Binding paymentSuccessBinding() {
        return BindingBuilder.bind(paymentSuccessQueue())
                .to(paymentSuccessExchange())
                .with(PAYMENT_SUCCESS_ROUTING_KEY);
    }

    /**
     * 库存扣减交换机
     */
    @Bean
    public TopicExchange inventoryDeductExchange() {
        return new TopicExchange(INVENTORY_DEDUCT_EXCHANGE, true, false);
    }

    /**
     * 库存扣减队列
     */
    @Bean
    public Queue inventoryDeductQueue() {
        return QueueBuilder.durable(INVENTORY_DEDUCT_QUEUE)
                .withArgument("x-dead-letter-exchange", "")
                .withArgument("x-dead-letter-routing-key", "order.inventory.deduct.dead")
                .build();
    }

    /**
     * 绑定库存扣减队列
     */
    @Bean
    public Binding inventoryDeductBinding() {
        return BindingBuilder.bind(inventoryDeductQueue())
                .to(inventoryDeductExchange())
                .with(INVENTORY_DEDUCT_ROUTING_KEY);
    }

    /**
     * 站内信通知交换机
     */
    @Bean
    public TopicExchange messageNotifyExchange() {
        return new TopicExchange(MESSAGE_NOTIFY_EXCHANGE, true, false);
    }

    /**
     * 站内信通知队列
     */
    @Bean
    public Queue messageNotifyQueue() {
        return QueueBuilder.durable(MESSAGE_NOTIFY_QUEUE).build();
    }

    /**
     * 绑定站内信通知队列
     */
    @Bean
    public Binding messageNotifyBinding() {
        return BindingBuilder.bind(messageNotifyQueue())
                .to(messageNotifyExchange())
                .with(MESSAGE_NOTIFY_ROUTING_KEY);
    }
}
