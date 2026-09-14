package com.petlife.life.front.module.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petlife.life.front.module.user.domain.entity.User;
import com.petlife.life.front.module.user.domain.vo.UserListVO;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper
public interface UserMapper extends BaseMapper<User> {



@Select("select id,email,password,username,avatar,gender,birthday,level,points,status,last_login_at,create_at,update_at from user where email = #{email}")
    User selectUserByEmail(String email);

//获取用户商铺信息
@Select("select id from t_shop where user_id = #{id} ")
    Long getShopId(Long id);

//获取用户的角色信息id
@Select("select role_id from user_role where user_id = #{receiverId}")
    Long getRoleIdByUserId(Long receiverId);

//获取用户真实姓名(用与后台管理)
@Select("select real_name from user where id = #{id}")
    String getRealNameById(Long id);

// 获取所有用户ID
    @Select("select user.id from user join user_role ur on user.id = ur.user_id where status = 1 and ur.role_id <> 3")
    List<Long> getAllUserIds();

    // 自定义XML查询：关联auth_record并聚合状态
    Page<UserListVO> selectUserListWithAuthStatus(
            Page<UserListVO> page,  // MyBatis-Plus分页参数
            @Param("currentUserId") Long currentUserId  // 排除当前登录用户
    );

    // 带关键词搜索+关联auth_record的分页查询
    Page<UserListVO> selectUserListWithAuthStatusByKeyword(
            Page<UserListVO> page,
            @Param("currentUserId") Long currentUserId,
            @Param("keyword") String keyword // 搜索关键词
    );

    // 根据用户ID列表获取用户角色信息
    @MapKey("user_id")
    List<Map<String, Object>> getUserRolesByIds(@Param("userIds") List<Long> offlineUserIds);

    // 获取用户昵称
    @Select("select username from user where id = #{id}")
    String getNickNameById(Long id);

    // 扣除用户余额（使用乐观锁）
    @Update("UPDATE user SET balance = balance - #{amount}, update_at = NOW() WHERE id = #{userId} AND balance >= #{amount}")
    int deductBalance(@Param("userId") Long userId, @Param("amount") BigDecimal amount);
}