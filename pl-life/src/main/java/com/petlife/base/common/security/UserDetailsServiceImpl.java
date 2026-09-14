package com.petlife.base.common.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.petlife.base.common.util.RegexUtils;
import com.petlife.life.front.module.user.domain.entity.Role;
import com.petlife.life.front.module.user.domain.entity.User;
import com.petlife.life.front.module.user.mapper.RoleMapper;
import com.petlife.life.front.module.user.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;

/*
* userDetailsService实现类
* */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    private final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(UserDetailsServiceImpl.class);

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private RoleMapper roleMapper;



    @Override
    public UserDetails loadUserByUsername(String email) {

        //logger.info("根据邮箱查询用户信息：{}", email);
        //校验邮箱是否为空
        if(!StringUtils.hasText(email)){
            throw new UsernameNotFoundException("邮箱不能为空！");
        }
        //校验邮箱格式
        if (RegexUtils.isEmailInvalid(email)) {
            throw new BadCredentialsException("邮箱格式不正确！");
        }

        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getEmail, email);
        //根据邮箱查询用户信息
        User user = userMapper.selectOne(queryWrapper);
        //logger.info("根据邮箱查询到的用户信息：{}", user);
        //User user = userMapper.selectUserByEmail(email);
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在！");
        }
        //校验用户账号状态
        if (user.getStatus() == 0) {
            throw new BadCredentialsException("账号已被禁用!");
        }
        //根据用户id查询角色名称
        List<String> permissions = roleMapper.selectRoleNamesByUserId(user.getId());
        return new LoginUser(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getPassword(),
                user.getAvatar(),
                user.getGender(),
                user.getBirthday(),
                user.getLevel(),
                user.getPoints(),
                user.getStatus(),
                user.getLastLoginAt(),
                permissions

        );

    }
    }