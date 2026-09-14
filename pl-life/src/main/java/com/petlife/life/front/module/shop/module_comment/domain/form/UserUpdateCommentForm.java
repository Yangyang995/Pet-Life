package com.petlife.life.front.module.shop.module_comment.domain.form;

import com.petlife.life.front.module.shop.module_product.enums.IsAnonymousEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * <p>
 * UserUpdateCommentForm
 * </p>
 * 用户修改评价表单
 * @author han
 * @Date 2026/3/27 19:42
 */
@Data
public class UserUpdateCommentForm {

    @Schema(description = "评价 ID")
    private String commentId;

    @Schema(description = "是否匿名(0-公开/1-匿名)")
    private IsAnonymousEnum isAnonymous;

    @Schema(description = "商品评分 1-5 分星")
    @Max(value = 5, message = "商品评分不能超过 5 分星")
    @Min(value = 0, message = "商品评分不能低于 0 分星")
    private Integer productScore;

    @Schema(description = "物流评分 1-5 分星")
    @Max(value = 5, message = "物流评分不能超过 5 分星")
    @Min(value = 0, message = "物流评分不能低于 0 分星")
    private Integer logisticsScore;

    @Schema(description = "服务评分 1-5 分星")
    @Max(value = 5, message = "服务评分不能超过 5 分星")
    @Min(value = 0, message = "服务评分不能低于 0 分星")
    private Integer serviceScore;

    @Schema(description = "评价正文")
    private String content;

    @Schema(description = "评价图片 URL(最多 5 张，逗号分隔)")
    private String imageUrls;

    @Schema(description = "评价视频 URL(最多 2 个)")
    private String videoUrl;


}
