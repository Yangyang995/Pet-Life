package com.petlife.life.front.module.foster.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "寄养机构审核卡片")
public class FosterAuditCard {
    @Schema(description = "待审核机构数量")
    private Integer auditCount;
    @Schema(description = "已入住机构数量")
    private Integer stayCount;
    @Schema(description = "今日寄养订单")
    private Integer todayOrderCount;
    @Schema(description = "环比增长")
    private Double chainGrowth;
    @Schema(description = "人气寄养机构")
    private String popularFosterProvider;

}
