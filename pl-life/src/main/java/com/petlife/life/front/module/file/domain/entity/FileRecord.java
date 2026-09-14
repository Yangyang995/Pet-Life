package com.petlife.life.front.module.file.domain.entity;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@Schema(description = "文件记录实体")
public class FileRecord {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "文件名")
    private String fileName;

    @Schema(description = "文件哈希值{MD5}")
    private String fileHash;

    @Schema(description = "文件大小")
    private Long fileSize;

    @Schema(description = "存储路径")
    private String src;

    @Schema(description = "分片上传任务ID")
    private String uploadId;

    @Schema(description = "是否已经合并{0:未合并,1:已合并}")
    private Integer isMerged;

    @Schema(description = "过期时间")
    private LocalDateTime expiredTime;
}
