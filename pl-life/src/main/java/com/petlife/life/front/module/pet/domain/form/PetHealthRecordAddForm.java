package com.petlife.life.front.module.pet.domain.form;

import com.petlife.life.front.module.pet.domain.vo.PhotoInfo;
import com.petlife.life.front.module.pet.enums.RecordTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class PetHealthRecordAddForm {

    @NotNull(message = "宠物ID不能为空")
    @Schema(description = "宠物ID")
    private Long petId;



    /**
     * 记录类型
     */
    @NotNull(message = "记录类型不能为空")
    @Schema(description = "记录类型", allowableValues = {"疫苗", " 驱虫", "病历", "成长记录", "其他"})
    private RecordTypeEnum recordType;


    /**
     * 记录日期
     */
    @Schema(description = "记录日期 格式：yyyy-MM-dd")
    private LocalDate date;

    /**
     * 下次提醒日期
     */
    @Schema(description = "下次提醒日期 格式：yyyy-MM-dd")
    private LocalDate nextReminderDate;

    /**
     * 医院名称
     */
    @Schema(description = "医院名称")
    private String hospital;

    /**
     * 医生姓名
     */
    @Schema(description = "医生姓名")
    private String doctor;
    /**
     * 药品信息
     */
    @Schema(description = "药品信息")
    private String medicine;

    @Schema(description = "疫苗类型")
    private String vaccineType;

    @Schema(description = "诊断信息")
    private String diagnosis;

    @Schema(description = "记录阶段")
    private String age;

    @Schema(description = "照片列表" )
    private List<PhotoInfo> photos;
}