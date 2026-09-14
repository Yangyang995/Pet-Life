package com.petlife.life.front.module.travel.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "景区服务新增/修改")
public class ScenicServiceForm {

    @NotNull
    @Schema(description = "景区产品ID（t_product.id，category=景点）")
    private Long productId;

    @NotBlank
    @Schema(description = "服务编码，唯一")
    private String serviceCode;

    @NotBlank
    @Schema(description = "服务名称")
    private String serviceName;

    @Schema(description = "说明")
    private String description;

    @NotNull
    private BigDecimal price;

    @Schema(description = "计价单位")
    private Integer unit;

    @Schema(description = "1上架 -1下架")
    private Integer status;

    @Schema(description = "排序")
    private Integer sortOrder;
}
