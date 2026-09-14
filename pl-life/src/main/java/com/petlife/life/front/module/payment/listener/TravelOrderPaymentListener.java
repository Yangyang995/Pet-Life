package com.petlife.life.front.module.payment.listener;

import com.petlife.life.front.module.payment.config.PaymentRabbitConfig;
import com.petlife.life.front.module.payment.message.TravelOrderPaymentMessage;
import com.petlife.life.front.module.travel.service.ProductOrderIService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 消费旅游订单支付消息，幂等更新订单为已支付（后续可在此对接第三方支付结果）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TravelOrderPaymentListener {

    private final ProductOrderIService productOrderIService;

    @RabbitListener(queues = PaymentRabbitConfig.TRAVEL_ORDER_QUEUE)
    public void onTravelOrderPayment(TravelOrderPaymentMessage message) {
        if (message == null || message.getOrderNo() == null || message.getUserId() == null) {
            log.warn("忽略非法支付消息: {}", message);
            return;
        }
        try {
            productOrderIService.applyPaymentSuccess(
                    message.getOrderNo(),
                    message.getUserId(),
                    message.getActualAmount());
        } catch (Exception e) {
            log.error("处理旅游订单支付失败 orderNo={}", message.getOrderNo(), e);
            throw e;
        }
    }
}
