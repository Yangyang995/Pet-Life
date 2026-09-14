package com.petlife.life.front.module.travel.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.travel.domain.dto.ScenicServiceForm;
import com.petlife.life.front.module.travel.domain.entity.ScenicServiceEntity;
import com.petlife.life.front.module.travel.domain.vo.ScenicServiceVO;

import java.util.List;

public interface ScenicServiceIService extends IService<ScenicServiceEntity> {

    ResponseDTO<List<ScenicServiceVO>> listByProductId(Long productId);

    ResponseDTO<Long> create(ScenicServiceForm form);

    ResponseDTO<Boolean> update(Long id, ScenicServiceForm form);

    ResponseDTO<Boolean> delete(Long id);
}
