package com.petlife.life.back.module.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petlife.life.back.module.shop.domain.entity.ProductAuditEntity;
import com.petlife.life.back.module.shop.domain.form.ProductAuditListForm;
import com.petlife.life.back.module.shop.domain.vo.ProductAuditListVO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductAuditMapper extends BaseMapper<ProductAuditEntity> {

    // 分页查询商品审核列表
    IPage<ProductAuditListVO> getProductAuditList(Page<ProductAuditListVO> page, ProductAuditListForm productAuditListForm);
}
