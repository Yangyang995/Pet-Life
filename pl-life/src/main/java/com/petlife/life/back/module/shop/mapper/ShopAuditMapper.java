package com.petlife.life.back.module.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petlife.life.back.module.shop.domain.entity.ShopAuditEntity;
import com.petlife.life.back.module.shop.domain.form.ShopAuditListForm;
import com.petlife.life.back.module.shop.domain.vo.ShopAuditListVO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ShopAuditMapper extends BaseMapper<ShopAuditEntity> {

    // 分页查询店铺审核列表
    IPage<ShopAuditListVO> getShopAuditList(Page<ShopAuditListVO> page, ShopAuditListForm shopAuditListForm);
}
