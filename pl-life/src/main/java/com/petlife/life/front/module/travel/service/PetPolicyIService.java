package com.petlife.life.front.module.travel.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.travel.domain.dto.PetPolicyDTO;
import com.petlife.life.front.module.travel.domain.entity.PetPolicyEntity;


public interface PetPolicyIService extends IService<PetPolicyEntity> {

    ResponseDTO<Boolean> addPetPolicy(PetPolicyDTO addForm);
    ResponseDTO<Boolean> updatePetPolicy(PetPolicyDTO updateForm);
    ResponseDTO<Boolean> deletePetPolicy(Long productId);
    ResponseDTO<PetPolicyEntity> getPetPolicy(Long productId);
}
