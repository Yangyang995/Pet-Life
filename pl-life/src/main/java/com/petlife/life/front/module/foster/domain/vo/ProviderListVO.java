package com.petlife.life.front.module.foster.domain.vo;


import com.petlife.life.front.module.foster.enums.ProviderTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "寄养方列表视图对象")
public class ProviderListVO {
    @Schema(description = "寄养方ID")
    private Long id;
    @Schema(description = "名称")
    private String name;
    @Schema(description = "类型")
    private ProviderTypeEnum type;
    @Schema(description = "经度")
    private Double lng;
    @Schema(description = "纬度")
    private Double lat;
    @Schema(description = "地址")
    private String address;
    @Schema(description = "封面照片URL")
    private String cover;
    @Schema(description = "评论数量")
    private Integer reviewCount;
    @Schema(description = "评分")
    private BigDecimal rating;
    @Schema(description = "最低价格")
    private BigDecimal price;
    @Schema(description = "距离 ：单位为公里")
    private Double distance;
}
