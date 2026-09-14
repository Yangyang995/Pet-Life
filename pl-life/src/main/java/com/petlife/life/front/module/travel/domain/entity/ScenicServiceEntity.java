package com.petlife.life.front.module.travel.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_scenic_service")
@Schema(description = "景区可提供服务")
public class ScenicServiceEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("product_id")
    @Schema(description = "景区产品ID t_product.id")
    private Long productId;

    @TableField("service_code")
    private String serviceCode;

    @TableField("service_name")
    private String serviceName;

    private String description;

    private BigDecimal price;

    @Schema(description = "计价单位：1次 2人 3天等")
    private Integer unit;

    private Integer status;

    @TableField("sort_order")
    private Integer sortOrder;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
