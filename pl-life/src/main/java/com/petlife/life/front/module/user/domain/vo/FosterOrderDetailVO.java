package com.petlife.life.front.module.user.domain.vo;

import com.petlife.life.front.module.foster.enums.ProviderTypeEnum;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Data
public class FosterOrderDetailVO {
    // 订单基本信息
    private Long orderNo;
    private String orderStatusDesc; // 订单状态描述（如“已支付”）
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Date startDate;
    private Date endDate;
    private Integer totalDays;
    private String specialRequirements;
    private String emergencyPhone;
    private String userNotes;
    private String pictureUrl; // 图片URL

    // 金额信息
    private BigDecimal dailyPrice;
    private BigDecimal totalAmount;
    private BigDecimal actualPayAmount; // 实际支付金额（如果有）

    // 服务信息
    private String serviceName; // 基础服务名称

    // 宠物信息
    private String petType; // 宠物类型（如“小型犬”）
    private String petName; // 宠物名称

    // 寄养方信息
    private String fosterProviderName; // 寄养方家庭名称
    private ProviderTypeEnum fosterProviderType; // 寄养家庭类型
    private String providerName; // 寄养方名称
    private String providerPhone; // 寄养方联系电话
    private String providerAvatar; // 寄养方联系头像

    // 附加服务列表
    private List<AdditionalServiceVO> additionalServices;

    // 附加服务子VO
    @Data
    public static class AdditionalServiceVO {
        private String serviceName; // 附加服务名称
        private BigDecimal price; // 附加服务价格
    }
}