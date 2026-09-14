package com.petlife.life.front.module.pet.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.pet.domain.vo.PhotoInfo;
import com.petlife.life.front.module.pet.enums.RecordTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


/**
 * 宠物健康记录实体类
 * 对应数据库表：pet_health_record
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName(value = "pet_health_record", autoResultMap = true)
public class PetHealthRecordEntity {

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @TableField("pet_id")
    @Schema(description = "宠物ID")
    private Long petId;

    @TableField("record_type")
    @Schema(description = "记录类型 1-疫苗,2-驱虫,3-病历,4-成长 5-其他")
    private RecordTypeEnum recordType;

    /**
     * 记录日期
     */
    @TableField("date")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @Schema(description = "日期 格式：yyyy-MM-dd")
    private LocalDate date;


    @Schema(description = "下次提醒日期")
    @TableField("next_reminder_date")
    private LocalDate nextReminderDate;

    @Schema(description = "医院名称")
    @TableField("hospital")
    private String hospital;

    @Schema(description = "诊断结果")
    @TableField("diagnosis")
    private String diagnosis;

    @Schema(description = "药品")
    @TableField("medicine")
    private String medicine;

    @Schema(description = "疫苗类型")
    @TableField("vaccine_type")
    private String vaccineType;



    /**
     * 照片URL数组 (JSON格式存储)
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    @Schema(description = "照片URL数组")
    private List<PhotoInfo> photos;

    /**
     * 成长记录对应的时间范围
     */
    @Schema(description = "成长记录对应的时间范围")
    @TableField("age")
    private String age;

    /**
     * 创建时间
     */
    @TableField(value = "created_time", fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "创建时间 格式：yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @TableField(value = "updated_time", fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "更新时间 格式：yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;


    @TableField("is_deleted")
    @TableLogic
    @Schema(description = "是否已被删除")
    private Integer isDeleted;
}