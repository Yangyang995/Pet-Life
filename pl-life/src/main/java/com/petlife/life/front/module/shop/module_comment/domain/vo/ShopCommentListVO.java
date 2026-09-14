package com.petlife.life.front.module.shop.module_comment.domain.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.shop.module_comment.enums.CommentStatusEnums;
import com.petlife.life.front.module.shop.module_comment.enums.CommentTopEnums;
import com.petlife.life.front.module.shop.module_product.enums.IsAnonymousEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * ShopCommentListVO
 * </p>
 *  商家查看自己商品的评价记录
 * @author han
 * @Date 2026/3/28 14:56
 */
@Data
public class ShopCommentListVO {

    @Schema(description = "评价 ID")
    private String id;

    @Schema(description = "订单项 ID")
    private String orderItemId;

    @Schema(description = "商品 ID")
    private String productId;

    @Schema(description = "评价用户 ID")
    private Long userId;

    @Schema(description = "用户昵称")
    private String userNickname;

    @Schema(description = "用户头像 URL")
    private String userAvatar;

    @Schema(description = "是否匿名 (0-否/1-是)")
    private IsAnonymousEnum isAnonymous;

    @Schema(description = "商品评分 1-5 分星")
    private Integer productScore;

    @Schema(description = "物流评分 1-5 分星")
    private Integer logisticsScore;

    @Schema(description = "服务评分 1-5 分星")
    private Integer serviceScore;

    @Schema(description = "评价正文")
    private String content;

    @Schema(description = "评价图片 URL(最多 5 张，逗号分隔)")
    private String imageUrls;

    @Schema(description = "评价视频 URL(最多 2 个)")
    private String videoUrl;

    @Schema(description = "追评正文")
    private String appendContent;

    @Schema(description = "追评图片 URL(最多 5 张，逗号分隔)")
    private String appendImageUrls;

    @Schema(description = "追评视频 URL(最多 2 个)")
    private String appendVideoUrl;

    @Schema(description = "追评时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime appendTime;

    @Schema(description = "点赞数")
    private Long likeCount;

    @Schema(description = "回复数")
    private Long replyCount;

    @Schema(description = "状态 (1-正常/2-隐藏/3-违规封禁)")
    private CommentStatusEnums status;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

}
