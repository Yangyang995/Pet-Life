package com.petlife.life.back.module.shop.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.back.module.shop.enums.AuditResultEnum;
import com.petlife.life.back.module.shop.enums.AuditTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <p>
 * SkuAuditEntity
 * </p>
 *
 * @author han
 * @Date 2025/12/12 11:05
 */
@Data
@TableName("t_shop_sku_audit")
@Accessors(chain = true)
public class SkuAuditEntity {

    @Schema(description = "sku审核记录id")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "sku的id")
    private Long skuId;

    /*@Schema(description = "是否随商品添加标识(1-是/2-不是)")
    private Integer flag;*/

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
    private Long productId;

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

    @Schema(description = "删除标志(0-未删除,1-已删除)")
    private Integer isDeleted;

    @Schema(description = "审核类型(1-sku添加/2-sku修改)")
    private AuditTypeEnum auditType;


}
