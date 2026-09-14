package com.petlife.life.front.module.user.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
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
public class UserAuthListVO {
    private Long id;
    private String realName;
    private reviewStatusEnum status;
    private Integer gender;
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date birthday;
    private String address;
    private String email;
    private String account;
    private String avatar;
    private String userName;
    private Integer isDisabled;//0:禁用,1:启用


    public  static UserAuthListVO fromEntity(AuthRecord authRecord)
    {
        UserAuthListVO vo = new UserAuthListVO();
        BeanUtils.copyProperties(authRecord,vo);
        vo.setAccount(authRecord.getAccount());
        vo.setEmail(authRecord.getEmail());
        vo.setUserName(authRecord.getUsername());
        vo.setAvatar(authRecord.getAvatar());
        return vo;
    }
}
