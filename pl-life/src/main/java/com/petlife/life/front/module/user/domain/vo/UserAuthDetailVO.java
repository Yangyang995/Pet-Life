package com.petlife.life.front.module.user.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.base.common.util.SensitiveDataEncryptUtil;
import com.petlife.life.front.module.user.domain.entity.AuthRecord;
import com.petlife.life.front.module.user.enums.reviewStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserAuthDetailVO {
    private Long id;
    private String realName;
    private String idCard;
    private String pictureUrl;//其他的认证资料
    private reviewStatusEnum status;
    private Integer gender;
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date birthday;
    private String address;

    public static UserAuthDetailVO fromEntity(AuthRecord authRecord){
        UserAuthDetailVO vo = new UserAuthDetailVO();
        BeanUtils.copyProperties(authRecord,vo);
        vo.setIdCard(SensitiveDataEncryptUtil.decrypt(authRecord.getIdCard()));
        return vo;
    }

}
