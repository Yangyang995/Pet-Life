package com.petlife.life.front.module.travel.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;


@EqualsAndHashCode(callSuper = true)
@Data
public class RoomTypeUpdateDTO extends RoomTypeDTO {
    @NotNull(message = "房型ID不能为空")
    @Schema(description = "房型ID")
    private Long id;
}
