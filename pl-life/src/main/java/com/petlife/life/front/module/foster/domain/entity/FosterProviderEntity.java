package com.petlife.life.front.module.foster.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import com.petlife.life.front.module.foster.enums.ProviderTypeEnum;
import com.petlife.life.front.module.pet.enums.PetTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 寄养服务提供方实体类
 */
@Data
@TableName("foster_providers")
@Schema(description = "寄养服务提供方实体")
public class FosterProviderEntity {

    @TableId(type = IdType.AUTO)
    @Schema(description = "寄养方ID")
    private Long id;

    @Schema(description = "类型 1:个人 2:机构")
    @JsonSetter(nulls = Nulls.SKIP)
    private ProviderTypeEnum providerType;

    @Schema(description = "创建人ID")
    private Long createBy;

    @Schema(description = "名称")
    private String name;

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

    @Schema(description = "评价数量")
    private Integer reviewCount;


    @Schema(description = "封面照片URL")
    private String cover;

    @Schema(description = "可接待宠物类型 1:猫 2:狗 3:鱼 4:鸟 5:兔 6:蛇 7:其他")
    //@TableField(typeHandler = PetTypeEnumListTypeHandler.class)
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
    private Integer status;

    @Schema(description = "审核时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime verifiedTime;

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;


}