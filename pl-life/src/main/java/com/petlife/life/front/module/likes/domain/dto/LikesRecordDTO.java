package com.petlife.life.front.module.likes.domain.dto;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "点赞记录dto")
public class LikesRecordDTO {
//    @Schema(description = "用户id")
//    private Long userId;

    @Schema(description = "业务id")
    private Long bizId;

    @Schema(description = "业务类型 1:order.review")
    private Integer bizType;
}
