package com.petlife.life.front.module.shop.module_comment.domain.form;

import com.petlife.base.common.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * UserMessageListForm
 * </p>
 * 留言列表查询参数
 * @author han
 * @Date 2026/3/28 15:53
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class UserMessageListForm extends PageParam {

    @Schema(description = "商品 ID")
    private String productId;

    @Schema(description = "排序方式 (0-全部/1-最新/时间倒序)")
    private Integer sortType = 0;


}
