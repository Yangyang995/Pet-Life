package com.petlife.life.front.module.shop.module_comment.domain.form;

import com.petlife.base.common.domain.PageParam;
import com.petlife.life.front.module.shop.module_comment.enums.ProductScoreEnums;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * ShopCommentListForm
 * </p>
 *
 * @author han
 * @Date 2026/3/28 15:02
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ShopCommentListForm extends PageParam {

    @Schema(description = "商品 ID")
    private String productId;

    @Schema(description = "评价类型")
    private ProductScoreEnums score;

    @Schema(description = "排序方式 (0-全部/1-最新/时间倒序)")
    private Integer sortType = 0;

}
