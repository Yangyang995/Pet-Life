package com.petlife.life.front.module.user.domain.Form;

import io.micrometer.common.lang.Nullable;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;
import java.util.List;


@Data
public class FosterOrdersForm {
    private Long serviceId;//服务ID
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date startDate;//寄养开始时间
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date endDate;//寄养结束时间
    private String petType;//宠物类型
    private String petName;//宠物姓名
    @Nullable
    private List<Long> additionalServiceId;//附加服务ID
    private String specialRequirements;//特殊要求
    private String emergencyPhone;//紧急联系电话
    private List<MultipartFile> pictureUrlList;//图片资料
    @Nullable
    private String userNotes;//用户备注

}
