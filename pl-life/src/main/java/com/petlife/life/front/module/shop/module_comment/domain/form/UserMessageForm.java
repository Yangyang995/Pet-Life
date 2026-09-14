package com.petlife.life.front.module.shop.module_comment.domain.form;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.shop.module_comment.enums.CommentStatusEnums;
import com.petlife.life.front.module.shop.module_comment.enums.CommentTopEnums;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * UserMessageForm
 * </p>
 *  用户留言表单
 * @author han
 * @Date 2026/3/28 15:50
 */
@Data
public class UserMessageForm {

    @Schema(description = "商品 id")
    private String productId;

    @Schema(description = "评论内容")
    private String content;

    @Schema(description = "图片 URL(最多 5 张，逗号分隔)")
    private String imageUrls;

}
