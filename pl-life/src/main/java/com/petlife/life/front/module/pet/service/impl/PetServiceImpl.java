package com.petlife.life.front.module.pet.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.util.CacheClient;
import com.petlife.base.config.AsyncConfig;
import com.petlife.life.front.config.BloomFilterHelper;
import com.petlife.life.front.module.pet.domain.entity.*;
import com.petlife.life.front.module.pet.domain.form.PetAddForm;
import com.petlife.life.front.module.pet.domain.form.PetUpdateForm;
import com.petlife.life.front.module.pet.domain.vo.PetHealthRecordVO;
import com.petlife.life.front.module.pet.domain.vo.PetVO;
import com.petlife.life.front.module.pet.mapper.PetHealthRecordMapper;
import com.petlife.life.front.module.pet.mapper.PetMapper;
import com.petlife.life.front.module.pet.service.PetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PetServiceImpl extends ServiceImpl<PetMapper, PetEntity> implements PetService {

    private final StringRedisTemplate stringRedisTemplate;
    private final PetMapper petMapper;
    private final BloomFilterHelper bloomFilterHelper;
    private final AsyncConfig asyncConfig;

    private static final String PET_PAGE_CACHE_PREFIX = "pet:page:";
    private static final String USRE_PET_LIST_CACHE_KEY = "user:pet:list:";


    private final PetHealthRecordMapper petHealthRecordMapper;
    private final CacheClient cacheClient;


    @Override
    public ResponseDTO<Boolean> savePet(PetAddForm petAddForm) {
        PetEntity petEntity = new PetEntity();
        BeanUtils.copyProperties(petAddForm, petEntity);
        petEntity.setCreateTime(LocalDateTime.now());
        petEntity.setUpdateTime(LocalDateTime.now());
        petEntity.setIsDeleted(0);

        boolean result = this.save(petEntity);
        //异步重建缓存
        extracted(petEntity.getUserId());

        return ResponseDTO.success(result);
    }



    @Override
    public ResponseDTO<Boolean> deletePetById(Long petId) {
        boolean result = this.removeById(petId);
        log.info("删除宠物信息：{}", result);

        // 清除相关缓存
        clearPageCache();
        stringRedisTemplate.delete("pet:detail:" + petId);

        return ResponseDTO.success(result);
    }

    @Override
    @Transactional
    public ResponseDTO<Boolean> deletePetsByIds(List<Long> ids) {
        boolean result = this.removeByIds(ids);

        // 清除相关缓存
        clearPageCache();
        ids.forEach(id -> stringRedisTemplate.delete("pet:detail:" + id));

        return ResponseDTO.success(result);
    }

    @Override
    public ResponseDTO<Boolean> updatePet(PetUpdateForm petUpdateForm) {
        PetEntity petEntity = new PetEntity();
        BeanUtils.copyProperties(petUpdateForm, petEntity);
        petEntity.setUpdateTime(LocalDateTime.now());

        boolean result = this.updateById(petEntity);

        stringRedisTemplate.delete("pet:detail:" + petEntity.getId());
        //异步重建缓存
        extracted(petEntity.getUserId());

        return ResponseDTO.success(result);
    }

    @Override
    public ResponseDTO<List<PetVO>> listPetsByUserID(Long userID) {
        List<PetVO> list = cacheClient.queryWithList(USRE_PET_LIST_CACHE_KEY , userID, PetVO.class,this::getPetsVOByUserId, 1L, TimeUnit.HOURS);

        return ResponseDTO.success(list);
    }

    public List<PetVO> getPetsVOByUserId(Long userId) {
        log.info("根据用户ID查询宠物信息：{}", userId);
        List<PetEntity> petEntities = petMapper.selectList(new LambdaQueryWrapper<PetEntity>()
                .eq(PetEntity::getUserId, userId)
                .eq(PetEntity::getIsDeleted, 0));
        // 查询宠物健康记录
        // 转换健康记录

        return petEntities.parallelStream().map(petEntity -> {
            PetVO petVO = new PetVO();
            BeanUtils.copyProperties(petEntity, petVO);
            petVO.setAge(petEntity.getBirthday().until(LocalDate.now()).getYears());

            // 查询宠物健康记录
            List<PetHealthRecordEntity> healthRecords = petHealthRecordMapper.selectList(
                    new LambdaQueryWrapper<PetHealthRecordEntity>()
                            .eq(PetHealthRecordEntity::getPetId, petEntity.getId())
                            .eq(PetHealthRecordEntity::getIsDeleted, 0)
            );

            // 转换健康记录
            PetVO converted = convertToPetVO(healthRecords);
            petVO.setHealthRecords(converted.getHealthRecords());
            petVO.setGrowthRecords(converted.getGrowthRecords());

            return petVO;
        }).collect(Collectors.toList());
    }





    @Override
    public ResponseDTO<PetVO> getPetById(Long petId) {
        PetEntity petEntity = petMapper.selectById(petId);
        if (petEntity == null) {
            return ResponseDTO.fail("宠物不存在");
        }
        PetVO petVO = new PetVO();
        BeanUtils.copyProperties(petEntity, petVO);
        petVO.setAge(petEntity.getBirthday().until(LocalDate.now()).getYears());
        List<PetHealthRecordEntity> healthRecords = petHealthRecordMapper.selectList(
                new LambdaQueryWrapper<PetHealthRecordEntity>()
                        .eq(PetHealthRecordEntity::getPetId, petEntity.getId())
                        .eq(PetHealthRecordEntity::getIsDeleted, 0)
        );

        // 转换健康记录
        PetVO converted = convertToPetVO(healthRecords);
        petVO.setHealthRecords(converted.getHealthRecords());
        petVO.setGrowthRecords(converted.getGrowthRecords());

        return ResponseDTO.success(petVO);
    }

    /**
     * 转换宠物健康记录实体列表为VO对象
     * @param entityList 宠物健康记录实体列表
     * @return 转换后的VO对象
     */
    public PetVO convertToPetVO(List<PetHealthRecordEntity> entityList) {
        PetVO result = new PetVO();
        PetHealthRecordVO petHealthRecordVO = new PetHealthRecordVO();
        List<Medical> medicalList = new ArrayList<>();
        List<Deworming> dewormingList = new ArrayList<>();
        List<Vaccine> vaccineList = new ArrayList<>();
        List<GrowthRecords> growthList = new ArrayList<>();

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
                case GROWTH:
                    GrowthRecords growth = new GrowthRecords();
                    BeanUtils.copyProperties(entity, growth);
                    growthList.add(growth);
                    break;
            }
        });
        petHealthRecordVO.setVaccineList(vaccineList);
        petHealthRecordVO.setDewormingList(dewormingList);
        petHealthRecordVO.setMedicalList(medicalList);
        result.setHealthRecords(petHealthRecordVO);
        result.setGrowthRecords(growthList);

        return result;
    }



    /**
     * 清除分页缓存
     */
    private void clearPageCache() {
        Set<String> keys = stringRedisTemplate.keys(PET_PAGE_CACHE_PREFIX + "*");
        if (keys != null && !keys.isEmpty()) {
            stringRedisTemplate.delete(keys);
        }
    }

    /**
     *
     * 判断是否在布隆过滤器中
     * @param key 待检查元素
     * @return true：可能存在（存在误判可能）；false：一定不存在
     */
    public boolean existOrNot(Long key) {
        return bloomFilterHelper.mightContain(String.valueOf(key));
    }

    /**
     * 异步重建用户宠物列表缓存
     * @param userId 用户ID
     */
    private void extracted(Long userId ) {
        CompletableFuture.runAsync(() ->{
            List<PetVO> petVOS = getPetsVOByUserId(userId);
            cacheClient.setWithLogicalExpire(USRE_PET_LIST_CACHE_KEY + userId, petVOS, 1L, TimeUnit.HOURS);
        },asyncConfig.getAsyncExecutor());
    }
}