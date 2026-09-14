package com.petlife.life.front.module.file.domain.form;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "分片上传文件表单")
public class FileForm {
    @Schema(description = "文件MD5哈希值")
    private String fileHash;

    @Schema(description = "文件完成的存储路径")
    private String fileName;

    @Schema(description = "文件大小")
    private Long fileSize;

    @Schema(description = "分片数量")
    private Integer chunkCount;
}
