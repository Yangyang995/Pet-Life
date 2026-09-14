package com.petlife.life.front.module.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petlife.life.front.module.user.domain.entity.Role;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface RoleMapper extends BaseMapper<Role> {

    @Select("SELECT r.role_name\n" +
            "    FROM user_role ur\n" +
            "    LEFT JOIN role r ON ur.role_id = r.id\n" +
            "    WHERE ur.user_id = #{userId}")
    List<String> selectRoleNamesByUserId(Long userId);
}
