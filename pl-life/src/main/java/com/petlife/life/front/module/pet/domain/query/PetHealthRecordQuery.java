package com.petlife.life.front.module.pet.domain.query;

import com.petlife.base.common.domain.PageParam;
import com.petlife.life.front.module.pet.enums.RecordTypeEnum;
import lombok.Data;

import java.time.LocalDate;

@Data
public class PetHealthRecordQuery extends PageParam {

    /**
     * 健康记录ID
     */
    private Long id;

    /**
     * 宠物ID
     */
    private Long petId;

    /**
     * 记录类型
     */
    private RecordTypeEnum recordType;

    /**
     * 记录标题（模糊查询）
     */
    private String title;

    /**
     * 详细描述（模糊查询）
     */
    private String description;

    /**
     * 最小记录日期
     */
    private LocalDate recordDateStart;

    /**
     * 最大记录日期
     */
    private LocalDate recordDateEnd;

    /**
     * 最小下次提醒日期
     */
    private LocalDate nextReminderDateStart;

    /**
     * 最大下次提醒日期
     */
    private LocalDate nextReminderDateEnd;

    /**
     * 医院名称（模糊查询）
     */
    private String hospital;

    /**
     * 医生姓名（模糊查询）
     */
    private String doctor;
}