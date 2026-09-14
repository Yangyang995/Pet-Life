package com.petlife.life.back.module.shop.domain.form;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.base.common.domain.PageParam;
import com.petlife.life.back.module.shop.enums.AuditResultEnum;
import com.petlife.life.back.module.shop.enums.AuditTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * <p>
 * SkuAuditListForm
 * </p>
 * sku审批列表表单
 * @author han
 * @Date 2026/3/22 08:36
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SkuAuditListForm extends PageParam {
    @Schema(description = "sku审核记录id")
    private Long id;

    @Schema(description = "sku编号")
    private String skuSn;

    @Schema(description = "审核类型(1-sku添加/2-sku修改)")
    private AuditTypeEnum auditType;
}
