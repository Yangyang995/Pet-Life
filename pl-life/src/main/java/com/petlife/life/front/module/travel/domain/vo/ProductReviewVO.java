package com.petlife.life.front.module.travel.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "产品评价VO")
public class ProductReviewVO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "产品ID")
    private Long productId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户昵称")
    private String userNickname;

    @Schema(description = "用户头像")
    private String userAvatar;

    @Schema(description = "父评价ID")
    private Long parentId;

    @Schema(description = "评分 1-5星")
    private Integer rating;

    @Schema(description = "评价内容")
    private String content;

    @Schema(description = "点赞数量")
    private Integer likedCount;

    @Schema(description = "是否点赞")
    private Boolean isLiked;

    @Schema(description = "评论数量")
    private Integer reviewCount;

    @Schema(description = "评价图片列表")
    private List<String> imageList;

    @Schema(description = "商家回复")
    private String merchantReply;

    @Schema(description = "是否删除")
    private Boolean isDeleted;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "追加评价列表")
    private List<ProductReviewVO> appendReviews;
}