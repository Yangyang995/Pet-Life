package com.petlife.life.front.module.shop.module_comment.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * ReplyCommentForm
 * </p>
 * 回复评价表单
 * @author han
 * @Date 2026/3/27 20:29
 */
@Data
public class ReplyCommentForm {

    @Schema(description = "评价 ID")
    private String commentId;

    @Schema(description = "回复内容")
    private String content;

    @Schema(description = "父级回复 ID（0=直接回复评价，其他=回复某人的回复）", defaultValue = "0")
    private String parentId = "0";

    @Schema(description = "被回复人的ID（回复某人时需要填写）")
    private String toUid;

}
