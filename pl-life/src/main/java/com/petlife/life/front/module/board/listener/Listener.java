/*
package com.petlife.life.front.module.board.listener;


import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.*;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class Listener {

    @RabbitListener(
            // 绑定队列到交换机
            bindings = @QueueBinding(
                    // 队列配置 ，durable = true 表示持久化
                    value = @Queue(
                            value = "petlife.board.queue",
                            arguments = @Argument(name = "x-queue-mode", value = "lazy"),// x-queue-mode: 队列模式，lazy 懒加载，表示队列中的消息会存储在磁盘中，而不是内存中
                            //value: 指定队列在 RabbitMQ 中的实际名称
            durable = "true"),
                    // 交换机配置，
                    exchange = @Exchange(
                            value = "petlife.board.exchange", // 交换机名称
                            type = ExchangeTypes.TOPIC), // 交换机类型，topic 交换机
                    key = "board.#")) // 路由键，匹配 board. 开头的路由键
    public void listener(String message) {
        //执行具体的业务逻辑
        System.out.println("监听到消息：" + message);
    }
    */
/*
    * 监听延迟队列
    * *//*

    @RabbitListener(bindings =
    @QueueBinding(
            value = @Queue(name = "delay.queue", durable = "true"),
            exchange = @Exchange(name = "delay.direct", delayed = "true"),
            key = "delay"
    )
    )
    public void listenDelayMessage(String msg){
        log.info("接收到delay.queue的延迟消息：{}", msg);
    }

    */
/*
    * 监听订单队列,
    * 声明一个延迟队列
    * 路由键为order.#
    * 当有消息发送到order.queue时，会被路由到delay.queue
    * *//*

    @RabbitListener(bindings =
    @QueueBinding(
            value = @Queue(name = "delay.queue", durable = "true"),
            exchange = @Exchange(name = "delay.topic", type = ExchangeTypes.TOPIC,delayed = "true"),
            key = "order.#"
    ))
    public void listenOrderMessage(String msg){
        System.out.println("监听订单队列,当前时间：" + System.currentTimeMillis());
        log.info("接收到order.queue的消息：{}", msg);
    }
}
*/
