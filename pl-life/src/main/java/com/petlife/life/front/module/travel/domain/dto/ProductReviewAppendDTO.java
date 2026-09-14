package com.petlife.life.front.module.travel.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "追加评价DTO")
public class ProductReviewAppendDTO {

    @NotNull(message = "父评价ID不能为空")
    @Schema(description = "父评价ID")
    private Long parentId;

    @Schema(description = "追加评价内容")
    private String content;

    @Schema(description = "追加评价图片，多个用逗号分隔")
    private String images;
}