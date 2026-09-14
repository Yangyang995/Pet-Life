package com.petlife.life.front.module.pet.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.util.BeanUtil;
import com.petlife.life.front.config.BloomFilterHelper;
import com.petlife.life.front.module.pet.domain.entity.*;
import com.petlife.life.front.module.pet.domain.form.PetHealthRecordAddForm;
import com.petlife.life.front.module.pet.domain.form.PetHealthRecordUpdateForm;
import com.petlife.life.front.module.pet.domain.vo.PetHealthRecordVO;
import com.petlife.life.front.module.pet.enums.RecordTypeEnum;
import com.petlife.life.front.module.pet.mapper.PetHealthRecordMapper;
import com.petlife.life.front.module.pet.service.PetHealthRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Slf4j
@RequiredArgsConstructor
@Service
public class PetHealthRecordServiceImpl extends ServiceImpl<PetHealthRecordMapper, PetHealthRecordEntity> implements PetHealthRecordService{


    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;
    private final BloomFilterHelper bloomFilterHelper;

    private static final String HEALTH_RECORD_PAGE_CACHE_PREFIX = "health_record:page:";
    private static final String HEALTH_RECORD_PET_CACHE_PREFIX = "health_record:pet:";

    private static final long DETAIL_CACHE_EXPIRE_HOURS = 2;

    @Override
    public ResponseDTO<?> saveHealthRecord(PetHealthRecordAddForm addForm) {
        PetHealthRecordEntity entity = new PetHealthRecordEntity();
        BeanUtils.copyProperties(addForm, entity);
        entity.setCreateTime(LocalDateTime.now());
        entity.setUpdateTime(LocalDateTime.now());
        entity.setIsDeleted(0);

        boolean result = this.save(entity);
        if (!result) {
            return ResponseDTO.fail("保存宠物健康记录失败");
        }

        return ResponseDTO.success(createTypedRecord(entity));
    }

    @Override
    public ResponseDTO<?> updateHealthRecord(PetHealthRecordUpdateForm updateForm) {
        PetHealthRecordEntity entity = new PetHealthRecordEntity();
        BeanUtils.copyProperties(updateForm, entity);
        entity.setUpdateTime(LocalDateTime.now());

        boolean result = this.updateById(entity);
        if (!result) {
            return ResponseDTO.fail("更新宠物健康记录失败");
        }

        return ResponseDTO.success(createTypedRecord(entity));
    }

    /**
     * 根据记录类型创建相应的记录对象
     * @param entity 健康记录实体
     * @return 对应类型的记录对象
     */
    private Object createTypedRecord(PetHealthRecordEntity entity) {
        switch (entity.getRecordType()) {
            case GROWTH:
                GrowthRecords growthRecords = new GrowthRecords();
                BeanUtil.copyProperties(entity, growthRecords);
                return growthRecords;
            case VACCINE:
                Vaccine vaccine = new Vaccine();
                BeanUtils.copyProperties(entity, vaccine);
                return vaccine;
            case DEWORMING:
                Deworming deworming = new Deworming();
                BeanUtils.copyProperties(entity, deworming);
                return deworming;
            default: // MEDICAL
                Medical medical = new Medical();
                BeanUtils.copyProperties(entity, medical);
                return medical;
        }
    }


    @Override
    public ResponseDTO<Long> deleteHealthRecordById(Long id) {
        PetHealthRecordEntity entity = this.getById(id);
        boolean result = this.removeById(id);

        // 清除相关缓存
        if (entity != null) {
            clearHealthRecordCache(entity.getPetId());
        }
        if (result) {
            return ResponseDTO.success(id);
        }
        return ResponseDTO.fail("删除宠物健康记录失败");
    }







    @Override
    public ResponseDTO<PetHealthRecordVO> listHealthRecordsByPetId(Long petId) {
        String cacheKey = HEALTH_RECORD_PET_CACHE_PREFIX + petId;
        log.info("获取宠物健康记录缓存Key：{}", cacheKey);

        // 校验布隆过滤器
        if (!bloomFilterHelper.mightContain(String.valueOf(petId))) {
            return ResponseDTO.fail("宠物健康记录不存在");
        }

        // 尝试从缓存获取
        PetHealthRecordVO cachedResult = getCachedResult(cacheKey);
        if (cachedResult != null) {
            return ResponseDTO.success(cachedResult);
        }

        // 查询数据库
        List<PetHealthRecordEntity> entityList = queryDatabase(petId);

        // 转换为VO并分类
        PetHealthRecordVO result = convertAndClassifyEntities(entityList);

        // 缓存结果
        cacheResult(cacheKey, result);

        return ResponseDTO.success(result);
    }

    @Override
    public ResponseDTO<List<GrowthRecords>> getGrowthRecordById(Long id) {
        List<PetHealthRecordEntity> entityList = this.list(new LambdaQueryWrapper<PetHealthRecordEntity>()
                .eq(PetHealthRecordEntity::getPetId, id)
                .eq(PetHealthRecordEntity::getIsDeleted, 0)
                .eq(PetHealthRecordEntity::getRecordType, RecordTypeEnum.GROWTH.getValue())
        );
        List<GrowthRecords> growthRecordsList = new ArrayList<>();
        entityList.forEach(entity -> {
            GrowthRecords growthRecords = new GrowthRecords();
            BeanUtils.copyProperties(entity, growthRecords);
            growthRecordsList.add(growthRecords);
        });
        return ResponseDTO.success(growthRecordsList);
    }

    private PetHealthRecordVO getCachedResult(String cacheKey) {
        String cachedListJson = stringRedisTemplate.opsForValue().get(cacheKey);
        if (cachedListJson != null) {
            try {
                return objectMapper.readValue(cachedListJson, PetHealthRecordVO.class);
            } catch (JsonProcessingException e) {
                log.warn("反序列化宠物健康记录缓存数据失败: {}", e.getMessage());
            }
        }
        return null;
    }

    private List<PetHealthRecordEntity> queryDatabase(Long petId) {
        LambdaQueryWrapper<PetHealthRecordEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PetHealthRecordEntity::getPetId, petId)
                .eq(PetHealthRecordEntity::getIsDeleted, 0)
                .orderByDesc(PetHealthRecordEntity::getDate);
        return this.list(queryWrapper);
    }

    public PetHealthRecordVO convertAndClassifyEntities(List<PetHealthRecordEntity> entityList) {
        PetHealthRecordVO result = new PetHealthRecordVO();
        List<Medical> medicalList = new ArrayList<>();
        List<Deworming> dewormingList = new ArrayList<>();
        List<Vaccine> vaccineList = new ArrayList<>();

        entityList.forEach(entity -> {
            switch (entity.getRecordType()) {
                case MEDICAL:
                    Medical medical = new Medical();
                    BeanUtils.copyProperties(entity, medical);
                    medicalList.add(medical);
                    break;
                case DEWORMING:
                    Deworming deworming = new Deworming();
                    BeanUtils.copyProperties(entity, deworming);
                    dewormingList.add(deworming);
                    break;
                case VACCINE:
                    Vaccine vaccine = new Vaccine();
                    BeanUtils.copyProperties(entity, vaccine);
                    vaccineList.add(vaccine);
                    break;
            }
        });
        result.setVaccineList(vaccineList);
        result.setDewormingList(dewormingList);
        result.setMedicalList(medicalList);

        return result;
    }

    private void cacheResult(String cacheKey, PetHealthRecordVO result) {
        try {
            String voListJson = objectMapper.writeValueAsString(result);
            stringRedisTemplate.opsForValue().set(cacheKey, voListJson, DETAIL_CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
        } catch (JsonProcessingException e) {
            log.warn("序列化宠物健康记录数据失败: {}", e.getMessage());
        }
    }



    /**
     * 清除健康记录相关缓存
     */
    private void clearHealthRecordCache(Long petId) {
        // 清除分页缓存
        Set<String> keys = stringRedisTemplate.keys(HEALTH_RECORD_PAGE_CACHE_PREFIX + "*");
        if (!keys.isEmpty()) {
            stringRedisTemplate.delete(keys);
        }

        // 清除宠物相关的缓存
        if (petId != null) {
            stringRedisTemplate.delete(HEALTH_RECORD_PET_CACHE_PREFIX + petId);
        }
    }
}