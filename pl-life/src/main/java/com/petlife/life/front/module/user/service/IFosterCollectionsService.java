package com.petlife.life.front.module.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.user.domain.Form.FosterServicesForm;
import com.petlife.life.front.module.user.domain.entity.FosterCollections;
import com.petlife.life.front.module.user.domain.vo.FosterServicesDetailVO;
import com.petlife.life.front.module.user.domain.vo.FosterServicesVO;

public interface IFosterCollectionsService extends IService<FosterCollections> {
    ResponseDTO<String> collectService(Long serviceId);

    ResponseDTO<String> deleteService(Long collectionId);

    ResponseDTO<PageResult<FosterServicesVO>> getCollections(Long userId, Integer pageNum, Integer pageSize);

    ResponseDTO<FosterServicesDetailVO> getCollectionsDetail(Long collectionId);
}
