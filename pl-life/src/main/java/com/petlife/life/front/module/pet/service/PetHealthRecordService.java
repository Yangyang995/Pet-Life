package com.petlife.life.front.module.pet.service;

import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.pet.domain.entity.GrowthRecords;
import com.petlife.life.front.module.pet.domain.form.PetHealthRecordAddForm;
import com.petlife.life.front.module.pet.domain.form.PetHealthRecordUpdateForm;
import com.petlife.life.front.module.pet.domain.vo.PetHealthRecordVO;

import java.util.List;

public interface PetHealthRecordService {

    /**
     * 新增健康记录
     * @param addForm 健康记录添加表单
     * @return 是否添加成功
     */
    ResponseDTO<?> saveHealthRecord(PetHealthRecordAddForm addForm);

    /**
     * 根据ID删除健康记录
     * @param id 健康记录ID
     * @return 是否删除成功
     */
    ResponseDTO<Long> deleteHealthRecordById(Long id);


    /**
     * 更新健康记录
     * @param updateForm 健康记录更新表单
     * @return 是否更新成功
     */
    ResponseDTO<?> updateHealthRecord(PetHealthRecordUpdateForm updateForm);



    /**
     * 根据宠物ID查询健康记录列表
     * @param petId 宠物ID
     * @return 健康记录VO列表
     */
    ResponseDTO<PetHealthRecordVO> listHealthRecordsByPetId(Long petId);

    /**
     * 根据ID查询成长记录
     * @param id 成长记录ID
     * @return 成长记录VO
     */
    ResponseDTO<List<GrowthRecords>> getGrowthRecordById(Long id);

}