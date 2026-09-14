package com.petlife.life.front.module.shop.module_comment.domain.vo;

/**
 * <p>
 * CommentReplyVO
 * </p>
 *
 * @author han
 * @Date 2026/3/28 09:52
 */

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CommentReplyVO {

    @Schema(description = "回复 ID")
    private String id;

    @Schema(description = "评价 ID")
    private String commentId;

    @Schema(description = "父级回复 ID（0=直接回复评价）")
    private String parentId;

    @Schema(description = "回复人昵称")
    private String fromNickname;

    @Schema(description = "回复人 id")
    private Long fromUid;

    @Schema(description = "回复人头像")
    private String fromAvatar;

    @Schema(description = "被回复人 ID")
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

    @Schema(description = "回复类型 (0-平台回复/1-商家回复/2-用户回复)")
    private Integer replyType;

    @Schema(description = "子回复列表（树状结构）")
    private List<CommentReplyVO> childReplies;

}
