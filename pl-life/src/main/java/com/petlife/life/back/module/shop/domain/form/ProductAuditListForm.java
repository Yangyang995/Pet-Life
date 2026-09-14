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
 * ProductAuditListForm
 * </p>
 * 商品审核列表查询表单
 * @author han
 * @Date 2026/3/21 11:18
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ProductAuditListForm extends PageParam {
    @Schema(description = "审核记录id")
    private Long id;

    @Schema(description = "商品编号")
    private String productSn;

    @Schema(description = "商品主标题")
    private String title;

    @Schema(description = "商品副标题")
    private String subTitle;

    @Schema(description = "商品详情")
    private String detail;

    @Schema(description = "审核类型(1-商品添加/2-商品修改)")
    private AuditTypeEnum auditType;

}
