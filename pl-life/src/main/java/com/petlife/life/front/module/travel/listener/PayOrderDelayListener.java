package com.petlife.life.front.module.travel.listener;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petlife.life.front.module.travel.constants.MqConstants;
import com.petlife.life.front.module.travel.constants.PayOrderStatus;
import com.petlife.life.front.module.travel.domain.entity.ProductOrderEntity;
import com.petlife.life.front.module.travel.mapper.ProductOrderMapper;
import com.petlife.life.front.module.travel.service.ProductOrderIService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

@Component
@RequiredArgsConstructor
@Slf4j
public class PayOrderDelayListener {

    private final ProductOrderMapper productOrderMapper;
    private final ProductOrderIService productOrderService;

    @RabbitListener(
            bindings = @QueueBinding(
                    value = @Queue(name = MqConstants.DELAY_ORDER_QUEUE_NAME,durable = "true"),
                    exchange = @Exchange(name = MqConstants.DELAY_EXCHANGE_NAME, delayed = "true"),
                    key = MqConstants.DELAY_ORDER_KEY
            )
    )
    public void handlePayOrderDelay(Map<String, Object> order) {
        String orderNo = (String)order.get("orderNo");
        ProductOrderEntity order1 = productOrderMapper.selectOne(new LambdaQueryWrapper<ProductOrderEntity>()
                .eq(ProductOrderEntity::getOrderNo, orderNo));
        if(Objects.isNull(order1) ) {
            log.info("支付订单延迟队列监听到订单不存在消息：{}", order);
            return;
        }

        if(Objects.equals(order1.getStatus(), PayOrderStatus.PENDING)) {
            productOrderMapper.update(new LambdaQueryWrapper<ProductOrderEntity>()
                    .eq(ProductOrderEntity::getOrderNo, orderNo)
                    .last("status = " + PayOrderStatus.CANCELLED)
            );
        }

    }

}
