package com.petlife.life.front.module.file.domain.entity;


import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@Schema(description = "上传任务实体")
public class UploadTask {
    @Schema(description = "主键ID")
    private Long Id;

    @Schema(description = "minio 分片上传任务ID")
    private String uploadId;

    @Schema(description = "分片索引")
    private Integer chunkIndex;

    @Schema(description = "分片指纹")
    private String chunkEtag;

    @Schema(description = "分片上传路径src")
    private String src;

    @Schema(description = "上传状态{0:待上传,1:已上传}")
    private Integer status;

    @Schema(description = "过期时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime expiredTime;
}
