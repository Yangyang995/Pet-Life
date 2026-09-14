package com.petlife.life.back.module.shop.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.back.module.shop.domain.form.ShopFreezeForm;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <p>
 * ShopFreezeTimeEntity
 * </p>
 *
 * @author han
 * @Date 2026/3/21 15:41
 */
@Data
@TableName("t_shop_freeze_time")
@Accessors(chain = true)
public class ShopFreezeTimeEntity {

    @Schema(description = "主键ID")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "商铺ID")
    private Long shopId;

    @Schema(description = "是否已解冻")
    private Boolean isUnfrozen;

    @Schema(description = "冻结开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime freezeStartTime;

    @Schema(description = "冻结结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime freezeEndTime;

    @Schema(description = "冻结天数")
    private Integer freezeDays;

    @Schema(description = "冻结类型")
    private ShopFreezeForm.FreezeTimeType freezeType;

    @Schema(description = "冻结原因")
    private String freezeReason;

    @Schema(description = "操作管理员ID")
    private Long operatorId;

    @Schema(description = "操作管理员姓名")
    private String operatorName;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /**
     * 计算冻结结束时间
     */
    public LocalDateTime calculateFreezeEndTime() {
        if (freezeType.isPermanent()) {
            return null; //永久冻结没有结束时间
        }

        int actualDays = freezeType.getActualDays(freezeDays);
        return freezeStartTime.plusDays(actualDays);
    }

    /**
     * 检查是否在冻结期内
     */
    public boolean isInFreezePeriod() {
        if (freezeType.isPermanent()) {
            return true; // 永久冻结始终在冻结期内
        }

        LocalDateTime now = LocalDateTime.now();
        return now.isAfter(freezeStartTime) && now.isBefore(freezeEndTime);
    }

    /**
     * 检查是否已过期
     */
    public boolean isExpired() {
        if (freezeType.isPermanent()) {
            return false; // 永久冻结不会过期
        }

        LocalDateTime now = LocalDateTime.now();
        return now.isAfter(freezeEndTime);
    }

}
