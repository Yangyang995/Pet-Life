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
import java.util.List;

/**
 * <p>
 * CommentListVO
 * </p>
 * 评价列表视图对象
 * @author han
 * @Date 2026/3/27 15:12
 */
@Data
public class CommentListVO {

    @Schema(description = "评价 ID")
    private String id;

    @Schema(description = "商品 ID")
    private String productId;

    @Schema(description = "评价用户 ID")
    private Long userId;

    @Schema(description = "用户昵称")
    private String userNickname;

    @Schema(description = "用户头像 URL")
    private String userAvatar;

    @Schema(description = "是否匿名(0-公开/1-匿名)")
    private IsAnonymousEnum isAnonymous;

    @Schema(description = "评价正文")
    private String content;

    @Schema(description = "评价图片 URL(最多 5 张，逗号分隔)")
    private String imageUrls;

    @Schema(description = "评价视频 URL(最多 2 个)")
    private String videoUrl;

    @Schema(description = "点赞数")
    private Long likeCount;

    @Schema(description = "回复数")
    private Long replyCount;

    @Schema(description = "发布时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "回复列表")
    private List<CommentReplyVO> replyList;

}
