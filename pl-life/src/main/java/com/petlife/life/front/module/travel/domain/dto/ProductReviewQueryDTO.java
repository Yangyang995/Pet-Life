package com.petlife.life.front.module.travel.domain.dto;

import com.petlife.base.common.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "产品评价查询DTO")
public class ProductReviewQueryDTO extends PageParam {

    @Schema(description = "产品ID")
    private Long productId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "评价类型 2-好评 1-差评 ")
    private Integer reviewType;

//    @Schema(description = "是否包含已删除评价")
//    private Boolean includeDeleted = false;
//
//    @Schema(description = "是否只查询主评价")
//    private Boolean onlyMainReview = true;
}