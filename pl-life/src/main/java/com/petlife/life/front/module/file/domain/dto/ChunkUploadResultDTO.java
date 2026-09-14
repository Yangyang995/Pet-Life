package com.petlife.life.front.module.file.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 分片上传结果DTO
 */
@Data
@Schema(description = "分片上传结果DTO 没用了")
public class ChunkUploadResultDTO {
    
    @Schema(description = "是否成功")
    private Boolean success;
    
    @Schema(description = "消息")
    private String message;
    
    @Schema(description = "文件唯一标识")
    private String fileId;
    
    @Schema(description = "当前已上传的分片索引")
    private Integer uploadedChunks;
    
    @Schema(description = "文件存储路径")
    private String filePath;
    
    @Schema(description = "是否需要继续上传")
    private Boolean needContinue;
    
    public ChunkUploadResultDTO() {
        this.success = false;
        this.needContinue = true;
    }
    
    public static ChunkUploadResultDTO success(String fileId, Integer uploadedChunks, String filePath) {
        ChunkUploadResultDTO result = new ChunkUploadResultDTO();
        result.setSuccess(true);
        result.setFileId(fileId);
        result.setUploadedChunks(uploadedChunks);
        result.setFilePath(filePath);
        result.setNeedContinue(uploadedChunks == null || uploadedChunks < 0);
        return result;
    }
    
    public static ChunkUploadResultDTO error(String message) {
        ChunkUploadResultDTO result = new ChunkUploadResultDTO();
        result.setSuccess(false);
        result.setMessage(message);
        return result;
    }
}