package com.petlife.base.common.security;


import com.petlife.life.front.module.user.domain.vo.UserVO;

/**
 * <p>
 * UserHolder
 * </p>
 *
 * @author han
 * @since 2025/7/21
 */
/*
* UserHolder:用于保存,获取和清除 当前登录用户的信息
* 用户登录后,将用户信息保存到ThreadLocal中
* 后续的请求可以从ThreadLocal中获取用户信息
* 当用户退出登录时,需要清除ThreadLocal中的用户信息
* */
public class UserHolder {
    private static final ThreadLocal<UserVO> tl = new ThreadLocal<>();

    public static void saveUser(UserVO user){
        tl.set(user);
    }

    public static UserVO getUser(){
        return tl.get();
    }

    public static void removeUser(){
        tl.remove();
    }
}
