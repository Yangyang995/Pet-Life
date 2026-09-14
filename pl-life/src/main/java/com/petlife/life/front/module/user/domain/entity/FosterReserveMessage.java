package com.petlife.life.front.module.user.domain.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.micrometer.common.lang.Nullable;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * 寄养预约异步处理消息实体
 */
@Data
@NoArgsConstructor
public class FosterReserveMessage {
    // 订单基础信息
    private long orderNo;
    private Long userId;
    private Long providerId;
    private Long serviceId;
    private String petType;
    private String petName;
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date startDate;
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date endDate;
    private int totalDays;
    private BigDecimal dailyPrice;
    private BigDecimal totalAmount;
    private String specialRequirements;
    private String emergencyPhone;
    @Nullable
    private String userNotes;
    
    // 需异步处理的参数
    @Nullable
    private List<Long> additionalServiceId;
    private String pictureUrl;
}