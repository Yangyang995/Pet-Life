package com.petlife.life.front.module.travel.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.life.front.module.travel.constants.ServiceProviderTypeConstants;
import com.petlife.life.front.module.travel.domain.dto.PetPolicyDTO;
import com.petlife.life.front.module.travel.domain.entity.PetPolicyEntity;
import com.petlife.life.front.module.travel.mapper.PetPolicyMapper;
import com.petlife.life.front.module.travel.service.PetPolicyIService;
import com.petlife.life.front.module.user.domain.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Objects;


@RequiredArgsConstructor
@Service
public class PetPolicyIServiceImpl extends ServiceImpl<PetPolicyMapper, PetPolicyEntity> implements PetPolicyIService {

   // private final HotelIService hotelService;

    @Override
    public ResponseDTO<Boolean> addPetPolicy(PetPolicyDTO addForm) {
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.fail("用户未登录");
        }
        Long userId = user.getId();
        PetPolicyEntity save = new PetPolicyEntity();
        // 1. 判断是酒店还是景区宠物政策
        // 2. 酒店宠物政策
        if(Objects.equals(addForm.getTypeId(), ServiceProviderTypeConstants.HOTEL)){
            // 2.1 酒店宠物政策
//            HotelEntity hotelEntity = hotelService.getById(addForm.getProductId());
//            if(hotelEntity == null){
//                return ResponseDTO.fail("酒店不存在");
//            }
//            if(!hotelEntity.getUserId().equals(userId)){
//                return ResponseDTO.fail("您没有权限添加宠物政策到该酒店");
//            }
//            if(hotelEntity.getIsPetFriendly() == 0){
//                return ResponseDTO.fail("该酒店不支持宠物政策");
//            }
            // 2.2 检查产品是否已存在宠物政策
            PetPolicyEntity exist = this.getOne(new LambdaQueryWrapper<PetPolicyEntity>()
                    .eq(PetPolicyEntity::getProviderId, addForm.getProviderId())
                    .eq(PetPolicyEntity::getTypeId, addForm.getTypeId())
            );
            if(exist != null){
                return ResponseDTO.fail("该产品已存在宠物政策");
            }
             BeanUtil.copyProperties(addForm, save);
             save.setCreateTime(LocalDateTime.now());
        }
        // 3. 景区宠物政策
        boolean res = this.save(save);
        if(!res){
            return ResponseDTO.fail("添加失败");
        }
        return ResponseDTO.success(true);
    }

    @Override
    public ResponseDTO<Boolean> updatePetPolicy(PetPolicyDTO updateForm) {
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.fail("用户未登录");
        }
        //1.判断是否存在宠物政策
        PetPolicyEntity petPolicyEntity = BeanUtil.copyProperties(updateForm, PetPolicyEntity.class);
        boolean res = this.updateById(petPolicyEntity);
        if(!res){
            return ResponseDTO.fail("更新失败");
        }
        return ResponseDTO.success(true);
    }

    @Override
    public ResponseDTO<Boolean> deletePetPolicy(Long productId) {
        boolean delete = this.removeById(productId);
        if(!delete){
            return ResponseDTO.fail("删除失败");
        }
        return ResponseDTO.success(true);
    }

    @Override
    public ResponseDTO<PetPolicyEntity> getPetPolicy(Long productId) {
        PetPolicyEntity petPolicyEntity = this.getById(productId);
        if(petPolicyEntity == null){
            return ResponseDTO.fail("该产品不存在宠物政策");
        }
        return ResponseDTO.success(petPolicyEntity);
    }
}
