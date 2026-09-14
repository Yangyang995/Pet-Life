package com.petlife.life.front.module.pet.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.pet.enums.GenderEnum;
import com.petlife.life.front.module.pet.enums.PetTypeEnum;
import com.petlife.life.front.module.pet.enums.SterilizationEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName(value = "pet", autoResultMap = true)
public class PetEntity {

    /**
     * 宠物ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 主人ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 宠物名称
     */
    @TableField("name")
    private String name;

    /**
     * 宠物类型 - 使用枚举映射
     * 数据库字段：type (整数类型)
     */
    @TableField("type")
    private PetTypeEnum type;

    /**
     * 品种
     */
    @TableField("breed")
    private String breed;

    /**
     * 宠物头像
     */
    @TableField("avatar")
    private String avatar;

    /**
     * 性别:1-公,2-母
     */
    @TableField("gender")
    private GenderEnum gender;

    /**
     * 生日
     */
    @TableField("birthday")
    private LocalDate birthday;

    /**
     * 体重(kg)
     */
    @TableField("weight")
    private BigDecimal weight;

    /**
     * 绝育情况:0-未绝育,1-已绝育
     */
    @TableField("sterilization")
    private SterilizationEnum sterilization;

    /**
     * 健康状态
     */
    @TableField("health_status")
    private String healthStatus;


    /**
     * 性格标签
     */
    @TableField(value = "character_tags", typeHandler = JacksonTypeHandler.class)
    private List<String> characterTags;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;

    /**
     * 是否已被删除1：是 0 ：不是
     */
    @TableField("is_deleted")
    private Integer isDeleted;
}