package com.petlife.life.back.module.shop.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petlife.life.back.module.shop.domain.form.SkuListForm;
import com.petlife.life.back.module.shop.domain.vo.SkuListVO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SkuManageMapper {
    // sku列表
    IPage<SkuListVO> getSkuList(Page<SkuListVO> page, SkuListForm skuListForm);
}
