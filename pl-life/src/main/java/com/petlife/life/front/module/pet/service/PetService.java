package com.petlife.life.front.module.pet.service;

import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.pet.domain.form.PetAddForm;
import com.petlife.life.front.module.pet.domain.form.PetUpdateForm;
import com.petlife.life.front.module.pet.domain.vo.PetVO;

import java.util.List;

public interface PetService {

    /**
     * 新增宠物信息
     * @param petAddForm 宠物添加表单
     * @return 是否添加成功
     */
    ResponseDTO<Boolean> savePet(PetAddForm petAddForm);

    /**
     * 根据ID删除宠物信息
     * @param id 宠物ID
     * @return 是否删除成功
     */
    ResponseDTO<Boolean> deletePetById(Long id);

    /**
     * 批量删除宠物信息
     * @param ids 宠物ID列表
     * @return 是否删除成功
     */
    ResponseDTO<Boolean> deletePetsByIds(List<Long> ids);

    /**
     * 更新宠物信息
     * @param petUpdateForm 宠物实体
     * @return 是否更新成功
     */
    ResponseDTO<Boolean> updatePet(PetUpdateForm petUpdateForm);



    /**
     * 批量查询宠物信息
     * @param  userID 用户ID
     * @return 宠物VO对象列表
     */
     ResponseDTO<List<PetVO>> listPetsByUserID(Long userID);

     /**
     * 根据ID查询宠物信息
     * @param id 宠物ID
     * @return 宠物VO对象
     */
     ResponseDTO<PetVO> getPetById(Long id);
}