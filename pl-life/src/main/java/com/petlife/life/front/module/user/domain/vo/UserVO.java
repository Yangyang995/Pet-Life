package com.petlife.life.front.module.user.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.user.domain.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserVO {
    private Long id;
    private String username;
    private String email;
    private String phone;
    private String avatar;
    private Integer gender;
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date birthday;
    private Integer level;
    private Integer points;
    private Integer status;
    private LocalDateTime lastLoginAt;
    private BigDecimal balance;



    public static UserVO convertFromUser(User user) {
        UserVO dto = new UserVO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setAvatar(user.getAvatar());
        dto.setGender(user.getGender());
        dto.setBirthday(user.getBirthday());
        dto.setLevel(user.getLevel());
        dto.setPoints(user.getPoints());
        dto.setStatus(user.getStatus());
        dto.setLastLoginAt(user.getLastLoginAt());
        dto.setBalance(user.getBalance());
        return dto;
    }


}
