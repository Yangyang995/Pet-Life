package com.petlife.life.back.module.shop.domain.form;

import com.petlife.life.back.module.shop.enums.AuditResultEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * <p>
 * AuditForm
 * </p>
 *
 * @author han
 * @since 2025/11/26
 */
@Data
public class AuditForm {

    @Schema(description = "审核内容id")
    @NotNull(message = "审核内容id不能为空")
    private Long auditContentId;

    @Schema(description = "审核记录id")
    @NotNull(message = "审核记录id不能为空")
    private Long auditRecordId;

    @Schema(description = "审核结果(可填 审核通过/审核不通过)")
    @NotNull(message = "审核结果不能为空")
    private AuditResultEnum auditResult;

    @Schema(description = "审核原因")
    @NotBlank(message = "审核原因不能为空")
    private String auditReason;

}
