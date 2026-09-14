package com.petlife.life.front.module.pet.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petlife.life.front.module.pet.domain.entity.PetEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;


@Mapper
public interface PetMapper extends BaseMapper<PetEntity> {
    @Select("select id from pet where is_deleted = 0")
    List<Long> getALlPetId();

}
