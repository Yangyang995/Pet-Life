package com.petlife.life.back.module.shop.service;

import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.back.module.shop.domain.form.ProductFreezeForm;
import com.petlife.life.back.module.shop.domain.form.ProductListForm;
import com.petlife.life.back.module.shop.domain.vo.ProductListVO;

public interface IProductManageService {

    // 分页查询商品列表
    ResponseDTO<PageResult<ProductListVO>> getPageProductList(ProductListForm productListForm);

    // 查询商品详情
    ResponseDTO<ProductListVO> getDetailProductById(String id);

    // 封禁商品
    ResponseDTO<String> banProduct(ProductFreezeForm productFreezeForm);

    // 解封商品
    ResponseDTO<String> unbanProduct(String id);

    // 删除商品
    ResponseDTO<String> deleteProduct(String id);
}
