package com.petlife.life.front.module.pet.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petlife.life.front.module.pet.domain.entity.PetHealthRecordEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PetHealthRecordMapper extends BaseMapper<PetHealthRecordEntity> {
    /**
     * 查询所有健康记录id
     * @return 所有健康记录id
     */
    @Select("select id from pet_health_record")
    List<Long> getALlHealthRecordId();
}