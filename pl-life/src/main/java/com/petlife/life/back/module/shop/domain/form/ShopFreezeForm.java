package com.petlife.life.back.module.shop.domain.form;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import static com.petlife.life.back.module.shop.domain.form.ShopFreezeForm.FreezeTimeType.CUSTOM;

/**
 * <p>
 * ShopFreezeForm
 * </p>
 *  商铺冻结表单
 * @author han
 * @Date 2026/3/21 14:42
 */
@Data
@Slf4j
public class ShopFreezeForm {

    @Schema(description = "商铺ID")
    @NotNull(message = "商铺ID不能为空")
    private String shopId;

    @Schema(description = "冻结原因")
    @NotNull(message = "冻结原因不能为空")
    private String freezeReason;

    @Schema(description = "冻结时间类型")
    @NotNull(message = "冻结时间类型不能为空")
    private FreezeTimeType freezeTimeType;

    @Schema(description = "自定义冻结天数（当冻结时间类型为CUSTOM时使用）")
    private Integer customFreezeDays;

    /**
     * 冻结时间类型枚举
     */
    @Getter
    public enum FreezeTimeType {
        DAY_7(7, "7天"),
        DAY_15(15, "15天"),
        DAY_30(30, "30天"),
        DAY_90(90, "90天"),
        PERMANENT(-1, "永久冻结"),
        CUSTOM(0, "自定义天数");

        @EnumValue
        private final int value;
        @JsonValue
        private final String desc;

        FreezeTimeType(int value, String desc) {
            this.value = value;
            this.desc = desc;
        }

        /**
         * 支持从字符串值创建枚举实例
         */
        @JsonCreator
        public static FreezeTimeType fromValue(String value) {
            if (value == null || value.trim().isEmpty()) {
                return null;
            }
            for (FreezeTimeType type : values()) {
                if (type.name().equalsIgnoreCase(value) ||
                        type.desc.equalsIgnoreCase(value)) {
                    return type;
                }
            }
            // 添加日志记录，便于调试
            log.warn("无法识别的冻结时间类型值: {}", value);
            return null;
        }

        /**
         * 获取实际的冻结天数
         */
        public int getActualDays(Integer customDays) {
            if (this == FreezeTimeType.CUSTOM && customDays != null && customDays > 0) {
                return customDays;
            }
            return this.value;
        }

        /**
         * 是否为永久冻结
         */
        public boolean isPermanent() {
            return this == PERMANENT;
        }
    }

    }
