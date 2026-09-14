package com.petlife.life.front.module.travel.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "景区服务项")
public class ScenicServiceVO {
    private Long id;
    private Long productId;
    private String serviceCode;
    private String serviceName;
    private String description;
    private BigDecimal price;
    private Integer unit;
    private Integer status;
    private Integer sortOrder;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
