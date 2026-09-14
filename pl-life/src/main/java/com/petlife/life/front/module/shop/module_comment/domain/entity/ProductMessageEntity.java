package com.petlife.life.front.module.shop.module_comment.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.shop.module_comment.enums.CommentStatusEnums;
import com.petlife.life.front.module.shop.module_comment.enums.CommentTopEnums;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <p>
 * ProductMessageEntity
 * </p>
 * 评论消息实体类
 * @author han
 * @Date 2026/3/26 15:52
 */
@Data
@TableName("t_shop_product_message")
@Accessors(chain = true)
public class ProductMessageEntity {

    @Schema(description = "评论 id")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "商品 id")
    private Long productId;

    @Schema(description = "评论用户 id")
    private Long userId;

    @Schema(description = "用户昵称")
    private String userNickname;

    @Schema(description = "用户头像")
    private String userAvatar;

    @Schema(description = "评论内容")
    private String content;

    @Schema(description = "图片 URL(最多 5 张，逗号分隔)")
    private String imageUrls;

    @Schema(description = "点赞数")
    private Long likeCount;

    @Schema(description = "回复数")
    private Long replyCount;

    @Schema(description = "是否置顶 (0-否/1-是)")
    private CommentTopEnums isTop;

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
