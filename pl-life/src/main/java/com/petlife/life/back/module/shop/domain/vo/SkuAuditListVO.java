package com.petlife.life.back.module.shop.domain.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.back.module.shop.enums.AuditResultEnum;
import com.petlife.life.back.module.shop.enums.AuditTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * SkuAuditListVO
 * </p>
 *  sku审批列表vo
 * @author han
 * @Date 2026/3/22 08:36
 */
@Data
public class SkuAuditListVO {

    @Schema(description = "sku审核记录id")
    private String id;

    @Schema(description = "sku的id")
    private String skuId;

    @Schema(description = "1-审核通过 2-审核不通过 3-审核中")
    private AuditResultEnum auditResult;

    @Schema(description = "审核人id")
    private Long auditorId;

    @Schema(description = "审核人姓名")
    private String auditorName;

    @Schema(description = "审核意见/原因")
    private String auditReason;

    @Schema(description = "审核时间")
    private LocalDateTime auditTime;

    @Schema(description = "所属商品id")
    private String productId;

    @Schema(description = "sku编号")
    private String skuSn;

    @Schema(description = "sku规格组合(json格式)")
    private String specJson;

    @Schema(description = "sku组合文本(前端展示)")
    private String specText;

    @Schema(description = "sku销售价")
    private Double price;

    @Schema(description = "sku市场价")
    private Double marketPrice;

    @Schema(description = "sku成本价")
    private Double costPrice;

    @Schema(description = "sku库存")
    private Long stock;

    @Schema(description = "sku主图")
    private String imageUrl;

    @Schema(description = "sku重量")
    private Double weight;

    @Schema(description = "sku体积")
    private Double volume;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    @Schema(description = "审核类型(1-sku添加/2-sku修改)")
    private AuditTypeEnum auditType;


}
