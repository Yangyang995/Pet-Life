package com.petlife.life.front.module.shop.module_comment.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.shop.module_comment.enums.MyCommentStatus;
import com.petlife.life.front.module.shop.module_product.enums.IsAnonymousEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * MyCommentListVO
 * </p>
 * 我的评价列表视图对象
 * @author han
 * @Date 2026/3/27 15:42
 */
@Data
public class MyCommentListVO {

    @Schema(description = "评价 ID")
    private String commentId;

    @Schema(description = "订单项 ID")
    private String orderItemId;

    @Schema(description = "商品 ID")
    private String productId;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "商品主图")
    private String productImage;

    @Schema(description = "商店名称")
    private String shopName;

    @Schema(description = "specJson")
    private String specJson;

    @Schema(description = "订单编号")
    private String orderSn;

    @Schema(description = "是否匿名(0-公开/1-匿名)")
    private IsAnonymousEnum isAnonymous;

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

    @Schema(description = "发布时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;


}
