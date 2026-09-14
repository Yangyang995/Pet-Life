package com.petlife.life.front.module.shop.module_product.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.shop.module_product.enums.StatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <p>
 * BrandEntity
 * 品牌实体类
 * </p>
 *
 * @author han
 * @since 2025/11/13
 */
@Data
@TableName("t_shop_brand")
@Accessors(chain = true)
public class BrandEntity {
    @Schema(description = "品牌ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "品牌名称")
    private String name;

    @Schema(description = "品牌logo")
    private String logo;

    @Schema(description = "品牌描述")
    private String description;

    @Schema(description = "品牌所属国家")
    private String country;

    @Schema(description = "品牌状态(0-禁用/1-启用)")
    private StatusEnum status;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    @Schema(description = "删除标志(0-未删除/1-已删除)")
    private Integer isDeleted;
}
