package com.petlife.life.front.module.shop.module_comment.domain.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.shop.module_comment.enums.CommentStatusEnums;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * UserMessageReplyVO
 * </p>
 *
 * @author han
 * @Date 2026/3/28 16:05
 */
@Data
public class UserMessageReplyVO {

    @Schema(description = "评论回复 id")
    private String id;

    @Schema(description = "评论 id")
    private String messageId;

    @Schema(description = "父级回复 id (0=直接回复评论)")
    private String parentId;

    @Schema(description = "回复人 id")
    private Long fromUid;

    @Schema(description = "回复人昵称")
    private String fromName;

    @Schema(description = "回复人头像")
    private String fromAvatar;

    @Schema(description = "被回复人 id")
    private Long toUid;

    @Schema(description = "被回复人昵称")
    private String toNickname;

    @Schema(description = "回复内容")
    private String content;

    @Schema(description = "回复时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime replyTime;

    @Schema(description = "回复点赞数")
    private Long likeCount;

    @Schema(description = "子回复列表（树状结构）")
    private List<UserMessageReplyVO> childReplies;

}
