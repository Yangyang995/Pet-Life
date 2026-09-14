package com.petlife.life.front.module.shop.module_comment.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.shop.module_comment.enums.CommentTypeEnums;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <p>
 * ProductCommentLikeEntity
 * </p>
 * 评价/评论点赞实体类
 * @author han
 * @Date 2026/3/26 15:53
 */
@Data
@TableName("t_shop_comment_like")
@Accessors(chain = true)
public class ProductCommentLikeEntity {

    @Schema(description = "评价点赞 id")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "评价/评论 id")
    private Long dataId;

    @Schema(description = "点赞用户 id")
    private Long userId;

    @Schema(description = "点赞内容类型 (1-评价/2-评价回复(评论)/3-留言回复)")
    private CommentTypeEnums likeType;

    @Schema(description = "是否取消点赞 (0-未取消/1-取消)")
    private Integer isCancel;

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
