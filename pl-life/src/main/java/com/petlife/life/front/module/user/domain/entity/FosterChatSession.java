package com.petlife.life.front.module.user.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 聊天会话表实体类
 * 对应表：foster_chat_session
 */
@Data
@TableName("foster_chat_session")
public class FosterChatSession {

    /**
     * 会话ID（主键）
     */
    @TableId(type = IdType.AUTO)
    private Long sessionId;

    /**
     * 会话方1（关联user.id）
     */
    private Long user1Id;

    /**
     * 会话方2（关联user.id）
     */
    private Long user2Id;

    /**
     * 最后一条消息内容
     */
    private String lastMsgContent;

    /**
     * 最后一条消息时间
     */
    private LocalDateTime lastMsgTime;

    /**
     * 未读消息数
     */
    private Integer unreadCount;

    /**
     * 是否删除：0-正常，1-删除（默认0）
     */
    private Integer isDeleted;
}