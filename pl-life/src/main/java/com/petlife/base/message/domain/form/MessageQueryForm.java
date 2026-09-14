package com.petlife.base.message.domain.form;

import com.petlife.base.common.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.hibernate.validator.constraints.Length;

import java.time.LocalDateTime;

/**
 * <p>
 * MessageQueryForm
 * </p>
 *
 * @author han
 * @since 2025/11/28
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Accessors(chain = true)
public class MessageQueryForm extends PageParam {

    @Schema(description = "消息标题")
    @Length(max = 50, message = "消息标题最多50字符")
    private String messageTitle;

    @Schema(description = "消息内容")
    @Length(max = 200, message = "消息内容最多200字符")
    private String messageContent;

    @Schema(description = "消息类型")
    private Integer messageType;

    @Schema(description = "是否已读(0-未读/1-已读)")
    private Integer isRead;

    @Schema(description = "发送时间")
    private LocalDateTime sendTime;

}
