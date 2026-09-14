package com.petlife.life.front.module.foster.domain.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.base.common.handler.PetTypeEnumListTypeHandler;
import com.petlife.life.front.module.foster.enums.ProviderStatusEnum;
import com.petlife.life.front.module.foster.enums.ProviderTypeEnum;
import com.petlife.life.front.module.pet.enums.PetTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 寄养方视图对象
 */
@Data
@Schema(description = "寄养方视图对象")
public class ProviderVO {

    @Schema(description = "寄养方ID")
    private Long id;

    @Schema(description = "类型 1:个人 2:机构")
    private ProviderTypeEnum providerType;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "寄养家庭联系人ID")
    private Long userId;


    @Schema(description = "联系人姓名")
    private String contactName;

    @Schema(description = "联系人手机号")
    private String contactPhone;



    @Schema(description = "描述")
    private String description;

    @Schema(description = "省份")
    private String province;

    @Schema(description = "城市")
    private String city;

    @Schema(description = "区县")
    private String district;

    @Schema(description = "详细地址")
    private String detailAddress;

    @Schema(description = "经度")
    private Double longitude;

    @Schema(description = "纬度")
    private Double latitude;


    @Schema(description = "可接待宠物类型")
    @TableField(typeHandler = PetTypeEnumListTypeHandler.class)
    private List<PetTypeEnum> petTypes ;

    @Schema(description = "环境照片JSON数组")
    private String environmentPhotos;

    @Schema(description = "资质照片JSON数组")
    private String qualificationPhotos;

    @Schema(description = "服务评分")
    private BigDecimal serviceScore;

    @Schema(description = "环境评分")
    private BigDecimal environmentScore;

    @Schema(description = "沟通评分")
    private BigDecimal communicationScore;

    @Schema(description = "综合评分")
    private BigDecimal totalScore;

    @Schema(description = "总订单数")
    private Integer totalOrders;

    @Schema(description = "状态 0:待审核 1:已审核 2:已拒绝 3:已禁用")
    private ProviderStatusEnum status;


    @Schema(description = "审核时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime verifiedTime;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}