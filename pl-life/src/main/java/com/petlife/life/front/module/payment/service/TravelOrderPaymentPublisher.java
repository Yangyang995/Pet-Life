package com.petlife.life.front.module.payment.service;

import com.petlife.life.front.module.payment.config.PaymentRabbitConfig;
import com.petlife.life.front.module.payment.message.TravelOrderPaymentMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class TravelOrderPaymentPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publishPaymentRequest(String orderNo, Long userId, BigDecimal actualAmount) {
        TravelOrderPaymentMessage msg = new TravelOrderPaymentMessage(
                orderNo,
                userId,
                actualAmount,
                System.currentTimeMillis());
        rabbitTemplate.convertAndSend(
                PaymentRabbitConfig.EXCHANGE,
                PaymentRabbitConfig.TRAVEL_ORDER_ROUTING,
                msg);
    }
}
