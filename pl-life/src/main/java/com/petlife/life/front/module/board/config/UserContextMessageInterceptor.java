package com.petlife.life.front.module.board.config;

import com.petlife.base.common.security.UserHolder;
import com.petlife.life.front.module.user.domain.vo.UserVO;
import com.rabbitmq.client.Channel;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.listener.api.ChannelAwareMessageListener;
import org.springframework.stereotype.Component;

@Component
public class UserContextMessageInterceptor implements ChannelAwareMessageListener {

    @Override
    public void onMessage(Message message, Channel channel) throws Exception {
        try {
            // 从消息头提取用户信息
            MessageProperties properties = message.getMessageProperties();
            Long userId = (Long) properties.getHeader("X-User-Id");
            String username = (String) properties.getHeader("X-User-Name");
            String tenantId = (String) properties.getHeader("X-Tenant-Id");

            if (userId != null) {
                // 重建用户上下文
                UserVO loginUser = UserHolder.getUser();
             /*   loginUser.setUserId(userId);
                loginUser.setUsername(username);
                loginUser.setTenantId(tenantId);

                // 设置到当前线程
                UserContext.setCurrentUser(loginUser);

                log.debug("消费者端恢复用户上下文: userId={}", userId);*/
            }

            // 这里不直接处理消息，只是设置上下文
            // 实际的消息处理由 @RabbitListener 完成

        } catch (Exception e) {
            /*log.error("处理用户上下文失败", e);
            // 清理上下文
            UserContext.clear();*/
        }
    }
}