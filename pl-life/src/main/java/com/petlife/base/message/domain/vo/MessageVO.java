package com.petlife.base.message.domain.vo;

import com.petlife.base.message.constant.MessageTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <p>
 * MessageVO
 * </p>
 *
 * @author han
 * @since 2025/11/28
 */
@Data
@Accessors(chain = true)
public class MessageVO {

    @Schema(description = "消息id")
    private Long messageId;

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

    @Schema(description = "附带文件路径")
    private String attachment;

    @Schema(description = "发送时间(若为null,则没有发送)")
    private LocalDateTime sendTime;

    @Schema(description = "是否已读(0-未读/1-已读)")
    private Integer isRead;

    @Schema(description = "阅读时间")
    private LocalDateTime readTime;

}
