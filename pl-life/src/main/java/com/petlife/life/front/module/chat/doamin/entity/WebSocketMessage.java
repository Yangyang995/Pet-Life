package com.petlife.life.front.module.chat.doamin.entity;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class WebSocketMessage {
    /**
     * 发送者ID（关联user.id）
     */
    private Long senderId;

    /**
     * 发送者用户名
     */
    private String senderUsername;

    /**
     * 发送者头像链接
     */
    private String senderAvatar;

    /**
     * 接收者ID（关联user.id）
     */
    private Long receiverId;

    /**
     * 文本消息内容
     */
    private String content;

    /**
     * 图片链接
     */
    private String image;

    /**
     * 视频链接
     */
    private String video;

    public WebSocketMessage(Long senderId, String senderUsername,
                            String senderAvatar, Long receiverId,
                            String content, String image, String video) {
        this.senderId = senderId;
        this.senderUsername = senderUsername;
        this.senderAvatar = senderAvatar;
        this.receiverId = receiverId;
        this.content = content;
        this.image = image;
        this.video = video;
    }
}
