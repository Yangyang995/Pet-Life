package com.petlife.life.front.module.travel.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.travel.domain.dto.ScenicServiceForm;
import com.petlife.life.front.module.travel.domain.entity.ScenicServiceEntity;
import com.petlife.life.front.module.travel.domain.vo.ScenicServiceVO;
import com.petlife.life.front.module.travel.mapper.ScenicServiceMapper;
import com.petlife.life.front.module.travel.service.ScenicServiceIService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ScenicServiceIServiceImpl extends ServiceImpl<ScenicServiceMapper, ScenicServiceEntity> implements ScenicServiceIService {

    @Override
    public ResponseDTO<List<ScenicServiceVO>> listByProductId(Long productId) {
        if (productId == null) {
            return ResponseDTO.fail("产品ID不能为空");
        }
        List<ScenicServiceEntity> list = list(new LambdaQueryWrapper<ScenicServiceEntity>()
                .eq(ScenicServiceEntity::getProductId, productId)
                .orderByAsc(ScenicServiceEntity::getSortOrder)
                .orderByAsc(ScenicServiceEntity::getId));
        List<ScenicServiceVO> vos = list.stream().map(this::toVo).collect(Collectors.toList());
        return ResponseDTO.success(vos);
    }

    @Override
    public ResponseDTO<Long> create(ScenicServiceForm form) {
        long cnt = count(new LambdaQueryWrapper<ScenicServiceEntity>()
                .eq(ScenicServiceEntity::getProductId, form.getProductId())
                .eq(ScenicServiceEntity::getServiceCode, form.getServiceCode()));
        if (cnt > 0) {
            return ResponseDTO.fail("服务编码已存在");
        }
        ScenicServiceEntity e = new ScenicServiceEntity();
        BeanUtil.copyProperties(form, e);
        if (e.getStatus() == null) {
            e.setStatus(1);
        }
        if (e.getSortOrder() == null) {
            e.setSortOrder(0);
        }
        e.setCreateTime(LocalDateTime.now());
        if (!save(e)) {
            return ResponseDTO.fail("保存失败");
        }
        return ResponseDTO.success(e.getId());
    }

    @Override
    public ResponseDTO<Boolean> update(Long id, ScenicServiceForm form) {
        ScenicServiceEntity e = getById(id);
        if (e == null) {
            return ResponseDTO.fail("记录不存在");
        }
        if (!e.getProductId().equals(form.getProductId()) || !e.getServiceCode().equals(form.getServiceCode())) {
            long cnt = count(new LambdaQueryWrapper<ScenicServiceEntity>()
                    .eq(ScenicServiceEntity::getProductId, form.getProductId())
                    .eq(ScenicServiceEntity::getServiceCode, form.getServiceCode())
                    .ne(ScenicServiceEntity::getId, id));
            if (cnt > 0) {
                return ResponseDTO.fail("服务编码已存在");
            }
        }
        BeanUtil.copyProperties(form, e);
        e.setId(id);
        e.setUpdateTime(LocalDateTime.now());
        return ResponseDTO.success(updateById(e));
    }

    @Override
    public ResponseDTO<Boolean> delete(Long id) {
        return ResponseDTO.success(removeById(id));
    }

    private ScenicServiceVO toVo(ScenicServiceEntity e) {
        ScenicServiceVO vo = new ScenicServiceVO();
        BeanUtil.copyProperties(e, vo);
        return vo;
    }
}
