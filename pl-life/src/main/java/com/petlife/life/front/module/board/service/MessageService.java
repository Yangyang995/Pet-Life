/*
package com.petlife.life.front.module.board.service;

import cn.hutool.core.lang.UUID;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class MessageService {

    private final RabbitTemplate rabbitTemplate;

    private final ObjectMapper objectMapper;

    */
/**
     * 1. 简单发送 - 使用默认交换机
     *//*

    public void sendSimpleMessage(String queueName, Object message) {
        rabbitTemplate.convertAndSend(queueName, message);
    }

    */
/**
     * 2. 发送到指定交换机和路由键
     *//*

    public void sendToExchange(String exchange, String routingKey, Object message) {
        rabbitTemplate.convertAndSend(exchange, routingKey, message);
    }

    */
/**
     * 3. 发送延迟消息
     * @param exchange 交换机名称
     * @param routingKey 路由键
     * @param message 消息内容
     * @param timeOut 延迟时间（单位：毫秒）
     *//*

    public void sendDelayMessage(String exchange, String routingKey, Object message, Integer timeOut) throws JsonProcessingException {
        MessageProperties properties = new MessageProperties();
        //设置消息为JSON格式
       // properties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
        // 设置延迟时间（单位：毫秒）
       // properties.setDelay(timeOut);

        Message msg = MessageBuilder.withBody(objectMapper.writeValueAsBytes(message))
                .andProperties(properties)
                .build();

        rabbitTemplate.convertSendAndReceive(exchange, routingKey, msg);
    }
    */
/**
     * 发送消息并处理确认和返回
     * 支持重试机制和自定义消息属性
     *//*

    public void sendWithCallback(String exchange, String routingKey, Object message) {
        this.sendWithCallback(exchange, routingKey, message, 3, 1000);
    }
    
    */
/**
     * 发送消息并处理确认和返回（支持重试配置）
     * @param exchange 交换机名称
     * @param routingKey 路由键
     * @param message 消息内容
     * @param maxRetries 最大重试次数
     * @param retryInterval 重试间隔(毫秒)
     *//*

    public void sendWithCallback(String exchange, String routingKey, Object message, int maxRetries, long retryInterval) {
        // 生成唯一消息ID
        String messageId = UUID.randomUUID().toString();
        CorrelationData correlationData = new CorrelationData(messageId);
        
        // 设置发送消息的重试计数器
        int[] retries = {0};
        
        // 异步处理确认结果
        correlationData.getFuture().whenComplete((result, ex) -> {
            if (ex != null) {
                // 发生异常
                log.error("消息发送异常, ID: {}", messageId, ex);
                handleRetry(exchange, routingKey, message, maxRetries, retryInterval, retries, messageId);
            } else if (result != null) {
                if (result.isAck()) {
                    log.info("消息发送成功, ID: {}", messageId);
                } else {
                    log.error("消息发送失败, ID: {}, 原因: {}", messageId, result.getReason());
                    handleRetry(exchange, routingKey, message, maxRetries, retryInterval, retries, messageId);
                }
            }
        });
        
        try {
            // 发送消息，添加消息ID作为属性
            rabbitTemplate.convertAndSend(exchange, routingKey, message, msg -> {
                MessageProperties properties = msg.getMessageProperties();
                properties.setMessageId(messageId);
                properties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
                properties.setTimestamp(new java.util.Date());
                return msg;
            }, correlationData);
            
            log.debug("消息已发送到队列系统, ID: {}", messageId);
        } catch (Exception e) {
            log.error("消息发送失败, ID: {}", messageId, e);
            handleRetry(exchange, routingKey, message, maxRetries, retryInterval, retries, messageId);
        }
    }
    
    */
/**
     * 处理消息发送重试
     *//*

    private void handleRetry(String exchange, String routingKey, Object message, int maxRetries, 
                            long retryInterval, int[] retries, String messageId) {
        if (retries[0] < maxRetries) {
            retries[0]++;
            log.info("消息发送重试 {}/{}, ID: {}", retries[0], maxRetries, messageId);
            
            try {
                // 延迟重试
                Thread.sleep(retryInterval * retries[0]); // 指数退避策略
                
                // 创建新的CorrelationData用于重试
                CorrelationData newCorrelationData = new CorrelationData(messageId + "_retry_" + retries[0]);
                
                newCorrelationData.getFuture().whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("消息重试发送异常, ID: {}", messageId, ex);
                        handleRetry(exchange, routingKey, message, maxRetries, retryInterval, retries, messageId);
                    } else if (result != null && result.isAck()) {
                        log.info("消息重试发送成功, ID: {}, 重试次数: {}", messageId, retries[0]);
                    } else {
                        log.error("消息重试发送失败, ID: {}, 重试次数: {}", messageId, retries[0]);
                        handleRetry(exchange, routingKey, message, maxRetries, retryInterval, retries, messageId);
                    }
                });
                
                rabbitTemplate.convertAndSend(exchange, routingKey, message, newCorrelationData);
            } catch (Exception e) {
                log.error("消息重试机制异常, ID: {}", messageId, e);
            }
        } else {
            log.error("消息发送失败且超过最大重试次数, ID: {}", messageId);
            // 这里可以添加失败后的处理逻辑，如记录到数据库或发送告警
        }
    }
}*/
