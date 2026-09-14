package com.petlife.base.common.security;


import com.petlife.life.front.module.user.domain.entity.User;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.intellij.lang.annotations.JdkConstants;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.sql.Date;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@Accessors(chain = true)
public class LoginUser extends User implements UserDetails {

    private Long id;
    private String username;
    private String email;
    private String password;
    private String avatar;
    private Integer gender;
    private Date birthday;
    private Integer level;
    private Integer points;
    private Integer status;
    private LocalDateTime lastLoginAt;
    private List<String> permissions;
    public LoginUser(Long id, String username, String email, String password,
                     String avatar, Integer gender, Date birthday, Integer level,
                     Integer points, Integer status, LocalDateTime lastLoginAt, List<String> permissions) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.avatar = avatar;
        this.gender = gender;
        this.birthday = birthday;
        this.level = level;
        this.points = points;
        this.status = status;
        this.lastLoginAt = lastLoginAt;
        this.permissions = permissions;
    }

    @JsonIgnore
    private transient List<SimpleGrantedAuthority> authorities;

    // LoginUser.java
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if(authorities != null){
            return authorities;
        }
        authorities = permissions.stream()
                .map(permission -> new SimpleGrantedAuthority("ROLE_" + permission)) // 添加ROLE_前缀
                .collect(Collectors.toList());
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return status == 1;
    }



}