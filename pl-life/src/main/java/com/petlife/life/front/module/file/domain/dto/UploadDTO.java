package com.petlife.life.front.module.file.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
@Schema(description = "分片上传DTO")
public class UploadDTO {
    @Schema(description = "文件是否已经上传过")
    private Boolean exist;
    @Schema(description = "存储路径")
    private String src;
    @Schema(description = "分片上传id")
    private String uploadId;
    @Schema(description = "分片信息")
    private List<chunkInfo> chunkList;
    @Schema(description = "对象名")
    private String objectName;
    @Data
    static public class chunkInfo {
        @Schema(description = "分片索引")
        private Integer chunkIndex;
        @Schema(description = "分片上传路径URL")
        private String src;
    }
}
