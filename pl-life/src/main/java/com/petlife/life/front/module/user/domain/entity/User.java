package com.petlife.life.front.module.user.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.sql.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("user")
@Accessors(chain = true)
public class User {
    private Long id;
    private String username;
    private String email;
    private String phone;
    private String account;
    private String password;
    private String realName;
    private String idCard;
    private String avatar;
    private Integer gender;
    private Date birthday;
    private Integer level;
    private Integer points;
    private Integer status;
    private LocalDateTime lastLoginAt;
    private LocalDateTime createAt;
    private LocalDateTime updateAt;
    private BigDecimal balance;


}
