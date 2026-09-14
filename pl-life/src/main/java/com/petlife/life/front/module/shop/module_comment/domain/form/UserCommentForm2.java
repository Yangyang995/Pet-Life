package com.petlife.life.front.module.shop.module_comment.domain.form;

import com.petlife.life.front.module.shop.module_product.enums.IsAnonymousEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * UserCommentForm2
 * </p>
 * 追评表单
 * @author han
 * @Date 2026/3/27 15:09
 */
@Data
public class UserCommentForm2 {

    @Schema(description = "原评价 ID")
    private String commentId;

    @Schema(description = "追评正文")
    private String appendContent;

    @Schema(description = "追评图片 URL(最多 5 张，逗号分隔)")
    private String appendImageUrls;

    @Schema(description = "追评视频 URL(最多 2 个)")
    private String appendVideoUrl;

}
