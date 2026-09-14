package com.petlife.life.back.module.shop.service;


import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.back.module.shop.domain.form.ShopFreezeForm;
import com.petlife.life.back.module.shop.domain.form.ShopListForm;
import com.petlife.life.back.module.shop.domain.vo.ShopListVO;

public interface IShopManageService {

    // 分页查询店铺列表
    ResponseDTO<PageResult<ShopListVO>> getPageShopList(ShopListForm shopListForm);

    // 冻结商铺
    ResponseDTO<String> freezeShop(ShopFreezeForm shopFreezeForm);

    // 解冻商铺
    ResponseDTO<String> unfreezeShop(String shopId);

    // 检查商铺是否在冻结期内
    ResponseDTO<Boolean> checkFreezeShop(String shopId);

    // 注销商铺(同时也删除商铺)
    ResponseDTO<String> cancelShop(String shopId);

    // 获取商铺详情
    ResponseDTO<ShopListVO> getDetailShopById(String shopId);
}
