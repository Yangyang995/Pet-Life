package com.petlife.life.front.module.shop.module_comment.domain.form;

import com.petlife.base.common.domain.CommentPageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * CommentListForm
 * </p>
 * 评价分页查询列表表单
 * @author han
 * @Date 2026/3/27 15:19
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CommentListForm extends CommentPageParam {

     @Schema(description = "商铺 ID")
     private String shopId;

}
