package com.petlife.base.message.domain.form;

import com.petlife.base.message.constant.MessageTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * <p>
 * MessageSendForm
 * </p>
 *
 * @author han
 * @since 2025/11/28
 */
@Data
@Accessors(chain = true)
@Builder
@NoArgsConstructor  // 添加无参构造函数
@AllArgsConstructor // 添加全参构造函数
public class MessageSendForm {

    @Schema(description = "消息类型")
    @NotNull(message = "消息类型不能为空")
    private MessageTypeEnum messageType;

    @Schema(description = "接收者身份",hidden = true)
    private Long roleId;

    @Schema(description = "接收者ID")
    //@NotNull(message = "接收者ID不能为空")
    private Long receiverId;

    @Schema(description = "标题")
    @NotBlank(message = "标题不能为空")
    private String messageTitle;

    @Schema(description = "内容")
    @NotBlank(message = "内容不能为空")
    private String messageContent;

    @Schema(description = "发送人ID",hidden = true)
    private Long senderId;

    @Schema(description = "发送人名称",hidden = true)
    private String senderName;

    @Schema(description = "优先级：1-低，2-中，3-高")
    private Integer priority;

    @Schema(description = "附件路径")
    private String attachment;

    @Schema(description = "相关业务id")
    private String dataId;
}
