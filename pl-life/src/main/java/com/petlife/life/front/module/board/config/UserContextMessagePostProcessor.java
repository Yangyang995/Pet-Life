package com.petlife.life.front.module.board.config;

import com.petlife.base.common.security.UserHolder;
import com.petlife.life.front.module.user.domain.vo.UserVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.stereotype.Component;


@Slf4j
@Component
public class UserContextMessagePostProcessor implements MessagePostProcessor {
    @Override
    public Message postProcessMessage(Message message) throws AmqpException {
        // 获取当前线程的用户上下文
        UserVO currentUser = UserHolder.getUser();

        if (currentUser != null) {
            // 将用户信息放入消息头
            message.getMessageProperties().setHeader("X-User-Id", currentUser.getId());
            message.getMessageProperties().setHeader("X-User-Name", currentUser.getUsername());
            message.getMessageProperties().setHeader("X-Tenant-Id", currentUser.getLevel());
            // 记录日志
            log.debug("消息头注入用户信息: userId={}, username={}",
                    currentUser.getId(), currentUser.getUsername());
        }

        return message;
    }
}
