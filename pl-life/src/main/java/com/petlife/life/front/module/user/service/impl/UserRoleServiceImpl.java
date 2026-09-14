package com.petlife.life.front.module.user.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.life.front.module.user.domain.entity.UserRole;
import com.petlife.life.front.module.user.mapper.UserRoleMapper;
import com.petlife.life.front.module.user.service.IUserRoleService;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Service
@Primary
public class UserRoleServiceImpl extends ServiceImpl<UserRoleMapper, UserRole> implements IUserRoleService {
}
