package com.petlife.life.front.module.file.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 分片上传请求DTO
 */
@Data
@Schema(description = "分片上传请求DTO 没用了")
public class ChunkUploadDTO {

    
    @Schema(description = "文件名")
    private String fileName;

    
    @Schema(description = "总分片数")
    private Integer totalChunks;
    
    @Schema(description = "分片大小（字节）")
    private Long chunkSize;
    
    @Schema(description = "文件总大小（字节）")
    private Long totalSize;

    
    @Schema(description = "文件MD5值")
    private String fileMd5;

}