package com.petlife.life.front.module.user.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.user.domain.entity.User;
import com.petlife.life.front.module.user.enums.reviewStatusEnum;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
public class UserListVO {
    private Long authRecordId;
    private Integer status;
    private Integer gender;
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date birthday;
    private String email;
    private String account;
    private String avatar;
    private String userName;
    private String realName;
    private String statusDesc;

    public static UserListVO convertFromUser(User user) {
        UserListVO dto = new UserListVO();
        dto.setStatus(user.getStatus());
        dto.setGender(user.getGender());
        dto.setBirthday(user.getBirthday());
        dto.setEmail(user.getEmail());
        dto.setAccount(user.getAccount());
        dto.setAvatar(user.getAvatar());
        dto.setUserName(user.getUsername());
        dto.setRealName(user.getRealName());
        return dto;
    }
}
