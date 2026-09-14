package com.petlife.life.front.module.pet.domain.entity;


import com.petlife.life.front.module.pet.domain.vo.PhotoInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
public class GrowthRecords {
        @Schema(description = "记录ID")
        private Long id;
        @Schema(description = "记录年龄")
        private String age;
        @Schema(description = "照片列表")
        private List<PhotoInfo> photos;
}
