package com.petlife.life.front.module.travel.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.petlife.base.common.handler.StringListTypeHandler;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("t_product_review")
@Schema(description = "产品评价实体")
public class ProductReviewEntity {

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @TableField("order_id")
    @Schema(description = "订单ID")
    private Long orderId;

    @TableField("product_id")
    @Schema(description = "产品ID")
    private Long productId;

    @TableField("type_id")
    @Schema(description = "类型ID 1: 酒店 2: 景区")
    private Integer typeId;

    @TableField("user_id")
    @Schema(description = "用户ID")
    private Long userId;

    @TableField("parent_id")
    @Schema(description = "父评价ID，用于追加评价，NULL表示主评价")
    private Long parentId;

    @TableField("rating")
    @Schema(description = "评分 1-5星")
    private Integer rating;

    @TableField("content")
    @Schema(description = "评价内容")
    private String content;

    @TableField(value = "images", typeHandler = StringListTypeHandler.class)
    @Schema(description = "评价图片，多个用逗号分隔")
    private List<String> images;

    @TableField("merchant_reply")
    @Schema(description = "商家回复")
    private String merchantReply;

    @TableField("liked_count")
    @Schema(description = "点赞数")
    private Integer likedCount;

    @TableField("disliked_count")
    @Schema(description = "点踩数")
    private Integer dislikedCount;

    @TableField("reply_count")
    @Schema(description = "回复数")
    private Integer replyCount;

    @TableField("is_deleted")
    @Schema(description = "是否删除 0-正常 1-已删除")
    private Boolean isDeleted;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}