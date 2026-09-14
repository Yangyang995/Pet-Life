package com.petlife.life.front.module.file.domain.form;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "确认分片上传表单")
public class ConfirmChunkForm {
    @Schema(description = "上传任务ID")
    private String uploadId;
    @Schema(description = "分片序号")
    private Integer chunkIndex;
    @Schema(description = "分片指纹")
    private String chunkEtag;
    @Schema(description = "是否成功上传")
    private Boolean success;
}
