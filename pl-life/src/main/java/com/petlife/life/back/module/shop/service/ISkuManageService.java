package com.petlife.life.back.module.shop.service;

import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.back.module.shop.domain.form.SkuListForm;
import com.petlife.life.back.module.shop.domain.vo.SkuListVO;

public interface ISkuManageService {

    // 分页查询sku列表
    ResponseDTO<PageResult<SkuListVO>> pageSkuList(SkuListForm skuListForm);

    // 查询sku详情
    ResponseDTO<SkuListVO> getDetailSkuById(Long skuId);

    // 强制删除sku
    ResponseDTO<String> forceDeleteSkuById(Long skuId);
}
