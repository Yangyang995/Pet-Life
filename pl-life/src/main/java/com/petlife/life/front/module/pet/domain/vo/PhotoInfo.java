package com.petlife.life.front.module.pet.domain.vo;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
public class PhotoInfo {
        /**
         * 照片URL
         */
        @Schema(description = "照片URL")
        private String src;
        /**
         * 照片描述
         */
        @Schema(description = "照片描述")
        private String description;
        /**
         * 照片日期
         */
        @Schema(description = "照片日期")
        private LocalDate date;
}
