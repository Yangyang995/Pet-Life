package com.petlife.life.front.module.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.user.domain.Form.AdditionalServicesForm;
import com.petlife.life.front.module.user.domain.Form.FosterSearchForm;
import com.petlife.life.front.module.user.domain.Form.FosterServicesForm;
import com.petlife.life.front.module.user.domain.entity.FosterServices;
import com.petlife.life.front.module.user.domain.vo.AdditionalServicesVO;
import com.petlife.life.front.module.user.domain.vo.FosterServicesDetailVO;
import com.petlife.life.front.module.user.domain.vo.FosterServicesVO;

import java.util.Map;

public interface IFosterServicesService extends IService<FosterServices> {
    ResponseDTO<Map<String, Object>> addFosterServices(FosterServicesForm fosterServicesForm);

    ResponseDTO<String> deleteFosterServices(Long id);

    ResponseDTO<FosterServicesDetailVO> getFosterServicesDetails(Long id);

    ResponseDTO<String> updateFosterServices(FosterServicesForm fosterServicesForm, Long id);

    ResponseDTO<PageResult<FosterServicesVO>> searchFosterServices(Long providerId, Integer pageNum, Integer pageSize);

    ResponseDTO<String> updateStatus(Long id, Integer status);

    ResponseDTO<PageResult<FosterServicesVO>> conditionQueryService(FosterSearchForm fosterSearchForm, Integer pageNum, Integer pageSize);

    ResponseDTO<int[]> getRecent30DaysVacancy(Long serviceId);

    ResponseDTO<String> addAdditionalServices(AdditionalServicesForm additionalServicesForm);

    ResponseDTO<PageResult<AdditionalServicesVO>> getAdditionalServices(Long serviceId, Integer pageNum, Integer pageSize);
}
