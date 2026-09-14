package com.petlife.life.front.module.foster.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.foster.domain.entity.FosterProviderEntity;
import com.petlife.life.front.module.foster.domain.form.ProviderAddForm;
import com.petlife.life.front.module.foster.domain.form.ProviderUpdateForm;
import com.petlife.life.front.module.foster.domain.query.ProviderMapQuery;
import com.petlife.life.front.module.foster.domain.query.ProviderQuery;
import com.petlife.life.front.module.foster.domain.query.ProviderQueryByRedis;
import com.petlife.life.front.module.foster.domain.vo.*;

import java.util.List;
import java.util.Map;

/**
 * 寄养方服务接口
 */
public interface FosterProviderService extends IService<FosterProviderEntity> {

    /**
     * 判断是否已经添加过寄养方了
     */
    ResponseDTO<Boolean> judgeByUserID();



    /**
     * 添加寄养方
     */
    ResponseDTO<Long> addProvider(ProviderAddForm addForm) throws InterruptedException, JsonProcessingException;

    /**
     * 更新寄养方
     */
    ResponseDTO<Boolean> updateProvider(ProviderUpdateForm updateForm);

    /**
     * 删除寄养方（逻辑删除）
     */
    ResponseDTO<Boolean> deleteProvider(Long id);

    /**
     * 根据ID查询寄养方
     */
    ResponseDTO<ProviderVO> getProviderById(Long id);

    /**
     * 分页查询寄养方列表
     */
    ResponseDTO<Page<ProviderVO>> getProviderPage(ProviderQuery query);

    /**
     * 审核寄养方
     */
    ResponseDTO<Boolean> verifyProvider(Long id, Integer status);

    /**
     * 根据用户ID查询寄养方
     */
    ResponseDTO<FosterProviderEntity> getProviderByUserId(Long userId);

    /**
     * 地图查询寄养方列表（支持地图边界、距离排序、智能筛选）
     */
    ResponseDTO<List<ProviderMapVO>> getProviderMapList(ProviderMapQuery query);

    /**
     * 获取地图标记点聚类数据
     */
    ResponseDTO<Map<String, Object>> getProviderMapClusters(ProviderMapQuery query);

    /**
     * 根据经纬度获取附近寄养方
     */

     ResponseDTO<PageResult<ProviderListVO>> queryProviderPage(ProviderQueryByRedis query) throws JsonProcessingException;

     /**
     * 后台分页查询寄养方列表
     */
     ResponseDTO<PageResult<ProviderAdminVO>> getProviderList(ProviderQuery query);

    /**
     *
     */
    ResponseDTO<FosterAuditCard> getFosterAuditCard();
}