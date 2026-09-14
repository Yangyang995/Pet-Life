package com.petlife.life.front.module.file.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
@Schema(description = "分片上传表单")
public class ChunkForm {
    @Schema(description = "文件上传id")
    private String uploadID;
    @Schema(description = "分片索引")
    private Long chunkIndex;
    @Schema(description = "分片文件")
    private MultipartFile file;
}
