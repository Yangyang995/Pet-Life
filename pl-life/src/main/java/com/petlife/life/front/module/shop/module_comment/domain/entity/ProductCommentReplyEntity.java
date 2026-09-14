package com.petlife.life.front.module.shop.module_comment.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.shop.module_comment.enums.CommentReplyTypeEnums;
import com.petlife.life.front.module.shop.module_comment.enums.CommentStatusEnums;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <p>
 * ProductCommentReplyEntity
 * </p>
 * 评价回复实体类
 * @author han
 * @Date 2026/3/26 15:52
 */
@Data
@TableName("t_shop_comment_reply")
@Accessors(chain = true)
public class ProductCommentReplyEntity {

    @Schema(description = "评价回复 id")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "评价 id")
    private Long commentId;

    @Schema(description = "回复类型 (1-商家回复/2-用户回复/0-平台回复)")
    private CommentReplyTypeEnums replyType;

    @Schema(description = "父级回复 id (0=直接回复评价)")
    private Long parentId;

    @Schema(description = "回复人 id")
    private Long fromUid;

    @Schema(description = "回复人昵称")
    private String fromNickname;

    @Schema(description = "回复人头像")
    private String fromAvatar;

    @Schema(description = "被回复人 id")
    private Long toUid;

    @Schema(description = "回复内容")
    private String content;

    @Schema(description = "回复点赞数")
    private Long likeCount;

    @Schema(description = "状态 (1-正常/2-隐藏/3-违规封禁)")
    private CommentStatusEnums status;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    @Schema(description = "删除标志 (0-未删除/1-已删除)")
    private Integer isDeleted;

    @Schema(description = "删除时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deletedTime;
}
