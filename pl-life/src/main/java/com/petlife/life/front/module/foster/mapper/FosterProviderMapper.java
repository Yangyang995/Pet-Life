package com.petlife.life.front.module.foster.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petlife.life.front.module.foster.domain.entity.FosterProviderEntity;
import com.petlife.life.front.module.foster.domain.query.ProviderQuery;
import com.petlife.life.front.module.foster.domain.vo.FosterAuditCard;
import com.petlife.life.front.module.foster.domain.vo.ProviderAdminVO;
import com.petlife.life.front.module.foster.domain.vo.ProviderVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 寄养方Mapper接口
 */
@Mapper
public interface FosterProviderMapper extends BaseMapper<FosterProviderEntity> {

    @Select("select id from foster_providers where create_by = #{userId}")
    Long getProviderIdByUserId(Long userId);

    @Select("select id from foster_providers")
    List<Long> getALlProviderId();

    ProviderVO getVOById(Long id);


    Page<ProviderAdminVO> getAdminProviderList(@Param("page") Page<ProviderAdminVO> page, @Param("query") ProviderQuery query);

    FosterAuditCard getAuditCard();
    @Select("select  SUM(total_orders) from foster_providers")
    int countTotalOrders();
}