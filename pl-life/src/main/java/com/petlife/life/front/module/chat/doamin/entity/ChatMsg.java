package com.petlife.life.front.module.chat.doamin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 聊天消息表实体类
 * 对应表：foster_chat_msg
 */
@Data
@TableName("chat_msg")
public class ChatMsg {

    /**
     * 消息ID（主键）
     */
    @TableId(type = IdType.AUTO)
    private Long msgId;

    /**
     * 关联会话ID（关联foster_chat_session.session_id）
     */
    private Long sessionId;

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

    /**
     * 是否已读：0-未读，1-已读（默认0）
     */
    private Integer isRead;

    /**
     * 发送时间
     */
    private LocalDateTime sendTime;

    /**
     * 是否删除：0-正常，1-删除（默认0）
     */
    private Integer isDeleted;

    private Integer type;

    private String shopTitle;

    private Double shopPrice;

    private Long shopSales;

    private String shopMainImage;

    private String serviceTitle;

    private String serviceDescription;

    private Integer serviceType;

    private BigDecimal servicePrice;

    private String servicePetType;
}
