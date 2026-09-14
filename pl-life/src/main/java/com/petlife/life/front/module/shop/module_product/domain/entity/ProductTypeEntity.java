package com.petlife.life.front.module.shop.module_product.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.shop.module_product.enums.LevelEnum;
import com.petlife.life.front.module.shop.module_product.enums.StatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <p>
 * ProductTypeEntity   商品类型实体类
 * </p>
 *
 * @author han
 * @since 2025/11/13
 */
@Data
@TableName("t_shop_type")
@Accessors(chain = true)
public class ProductTypeEntity {
    @Schema(description = "类型id")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "类型名称")
    private String name;

    @Schema(description = "父类型id")
    private Long parentId;

    @Schema(description = "类型描述")
    private String description;

    @Schema(description = "类型层级（1-顶级，2-二级，3-三级，最多支持3级）")
    private LevelEnum level;

    @Schema(description = "状态(0-禁用/1-启用)")
    private StatusEnum status;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    @Schema(description = "删除标志(0-未删除/1-已删除)")
    private Integer isDeleted;

    @Schema(description = "排序字段")
    private Integer sortOrder;

    @Schema(description = "类型图标")
    private String icon;


}
