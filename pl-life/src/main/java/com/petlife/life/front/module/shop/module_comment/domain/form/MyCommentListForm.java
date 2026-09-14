package com.petlife.life.front.module.shop.module_comment.domain.form;

import com.petlife.base.common.domain.PageParam;
import com.petlife.life.front.module.shop.module_comment.enums.MyCommentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import static com.petlife.life.front.module.shop.module_comment.enums.MyCommentStatus.PENDING;

/**
 * <p>
 * MyCommentListForm
 * </p>
 * 我的评价列表表单 查询参数
 * @author han
 * @Date 2026/3/27 15:44
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class MyCommentListForm extends PageParam {

    @Schema(description = "评价状态(1-待评价/2-可追评/3-已评价)")
    private MyCommentStatus commentStatus = PENDING;


}
