package com.petlife.life.front.module.shop.module_comment.domain.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.shop.module_comment.enums.CommentStatusEnums;
import com.petlife.life.front.module.shop.module_comment.enums.CommentTopEnums;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * UserMessageListVO
 * </p>
 * 用户留言列表VO
 * @author han
 * @Date 2026/3/28 15:51
 */
@Data
public class UserMessageListVO {

    @Schema(description = "留言 id")
    private String id;

    @Schema(description = "商品 id")
    private String productId;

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

    @Schema(description = "发布时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "回复列表")
    private List<UserMessageReplyVO> replyList;
}
