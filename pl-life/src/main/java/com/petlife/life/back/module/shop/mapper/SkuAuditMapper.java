package com.petlife.life.back.module.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petlife.life.back.module.shop.domain.entity.SkuAuditEntity;
import com.petlife.life.back.module.shop.domain.form.SkuAuditListForm;
import com.petlife.life.back.module.shop.domain.vo.SkuAuditListVO;
import com.petlife.life.back.module.shop.service.ISkuAuditService;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SkuAuditMapper extends BaseMapper<SkuAuditEntity> {

    //获取审批sku列表
    IPage<SkuAuditListVO> getSkuAuditList(Page<SkuAuditListVO> page, SkuAuditListForm skuAuditListForm);
}
