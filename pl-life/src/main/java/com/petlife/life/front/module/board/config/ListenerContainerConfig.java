package com.petlife.life.front.module.board.config;


import com.petlife.base.common.security.UserHolder;
import org.aopalliance.aop.Advice;
import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ListenerContainerConfig {

    @Autowired
    private UserContextMessageInterceptor userContextMessageInterceptor;

//    @Bean
//    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
//            ConnectionFactory connectionFactory) {
//
//        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
//        factory.setConnectionFactory(connectionFactory);
//
//        // 设置消息拦截器
//        factory.setAdviceChain(createAdviceChain());
//
//        return factory;
//    }

    private Advice[] createAdviceChain() {
        return new Advice[]{
                new MethodInterceptor() {
                    @Override
                    public Object invoke(MethodInvocation invocation) throws Throwable {
                        // 在方法执行前后处理用户上下文
                        Message message = (Message) invocation.getArguments()[1];
                        try {
                            // 设置用户上下文
                            userContextMessageInterceptor.onMessage(message, null);
                            // 执行实际业务方法
                            return invocation.proceed();
                        } finally {
                            // 清理用户上下文，防止内存泄漏
                            UserHolder.removeUser();
                        }
                    }
                }
        };
    }
}