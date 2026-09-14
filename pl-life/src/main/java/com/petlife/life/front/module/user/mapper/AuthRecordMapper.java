package com.petlife.life.front.module.user.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petlife.life.front.module.user.domain.entity.AuthRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AuthRecordMapper extends BaseMapper<AuthRecord> {

    /**
     * 连表查询认证记录 + 用户禁用状态
     * @param page 分页参数
     * @param queryWrapper 条件构造器
     * @return 分页的 AuthRecord（含 userStatus 字段）
     */
    IPage<AuthRecord> selectAuthRecordWithUserStatus(
            Page<AuthRecord> page,
            @Param(Constants.WRAPPER) Wrapper<AuthRecord> queryWrapper
    );
}
