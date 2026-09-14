package com.petlife.base.common.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 自定义PasswordEncoder实现
 * 基于BCrypt算法并预留扩展接口
 */
@Component
public class CustomPasswordEncoder implements PasswordEncoder {
    private final BCryptPasswordEncoder bCryptEncoder = new BCryptPasswordEncoder();

//使用算法对明文加密
    @Override
    public String encode(CharSequence rawPassword) {
        //可添加自定义前置处理逻辑
        return bCryptEncoder.encode(rawPassword);
    }

//验证密码是否匹配
    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        //可添加自定义验证逻辑
        return bCryptEncoder.matches(rawPassword, encodedPassword);  //明文 密文
    }

    //扩展方法：密码强度检查
    public boolean isPasswordStrong(String rawPassword) {
        return rawPassword.length() >= 8 &&
                rawPassword.matches(".*[A-Z].*") &&
                rawPassword.matches(".*[a-z].*") &&
                rawPassword.matches(".*\\d.*") &&
                rawPassword.matches(".*[!@#$%^&*()].*");
    }
}