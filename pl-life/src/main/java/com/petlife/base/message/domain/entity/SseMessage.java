package com.petlife.base.message.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.base.message.constant.MessageTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <p>
 * MessageEntity
 * </p>
 *
 * @author han
 * @since 2025/11/27
 */
@Data
@TableName("t_message")
@Accessors(chain = true)
public class SseMessage {

    @Schema(description = "消息id")
    @TableId(type = IdType.ASSIGN_ID)
    private Long messageId;

    @Schema(description = "发送类型")
    private Integer sendType;

    @Schema(description = "消息标题")
    private String messageTitle;

    @Schema(description = "消息内容")
    private String messageContent;

    @Schema(description = "消息类型")
    private MessageTypeEnum messageType;

    @Schema(description = "发送者id")
    private Long senderId;

    @Schema(description = "发送人名称")
    private String senderName;

    @Schema(description = "接受者id")
    private Long receiverId;

    @Schema(description = "接受者身份")
    private Long roleId;

    @Schema(description = "消息优先级(0-普通/1-重要/2-紧急)")
    private Integer priority;

    @Schema(description = "附带文件路径")
    private String attachment;

    @Schema(description = "数据id")
    private String dataId;

    @Schema(description = "发送时间(若为null,则没有发送)")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime sendTime;

    @Schema(description = "是否已读(0-未读/1-已读)")
    private Integer isRead;

    @Schema(description = "阅读时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime readTime;

    @Schema(description = "删除标志(0-未删除/1-已删除)")
    private Integer isDeleted;

    @Schema(description = "消息状态(1-正常/2-撤回)")
    private Integer status;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    @Schema(description = "撤回时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime recallTime;

}