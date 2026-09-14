package com.petlife.life.front.module.shop.module_market.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.shop.module_market.domain.entity.ShopCouponsEntity;
import com.petlife.life.front.module.shop.module_market.domain.form.ShopCouponAddForm;
import com.petlife.life.front.module.shop.module_market.domain.form.ShopCouponForm;
import com.petlife.life.front.module.shop.module_market.domain.form.ShopCouponUpdateForm;
import com.petlife.life.front.module.shop.module_market.domain.form.UserCouponForm;
import com.petlife.life.front.module.shop.module_market.domain.vo.ShopCouponVO;
import com.petlife.life.front.module.shop.module_market.domain.vo.UserCouponVO;
import com.petlife.life.front.module.shop.module_product.domain.vo.ProductTypeVO;

import java.util.List;

public interface IShopCouponsService extends IService<ShopCouponsEntity> {


    // 创建优惠券(商家端)
    ResponseDTO<String> createCouponByShop(ShopCouponAddForm shopCouponAddForm);

    // 获取该店铺商品类型(商家端)
    ResponseDTO<List<ProductTypeVO>> getProductTypesByShop();

    // 更新优惠券(商家端)
    ResponseDTO<String> updateCouponByShop(ShopCouponUpdateForm shopCouponUpdateForm);

    // 启用/禁用优惠券(商家端)
    ResponseDTO<String> updateCouponStatus(String couponId, Integer status);

    // 获取该店铺优惠券列表(商家端)
    ResponseDTO<PageResult<ShopCouponVO>> getCouponListByShop(ShopCouponForm shopCouponForm);

    // 删除优惠券(商家端)
    ResponseDTO<String> deleteCouponByShop(String couponId);

    // 获取优惠券详情(依据身份的不同展示不同的信息)
    ResponseDTO<?> getCouponDetail(String couponId);

    // 领取优惠券(用户端)
    ResponseDTO<String> receiveCoupon(String couponId);

    // 用户获取我的优惠券列表(用户端)
    ResponseDTO<PageResult<UserCouponVO>> getMyCouponsByUser(UserCouponForm form);

    // 用户批量删除优惠券(用户端)
    ResponseDTO<String> deleteCouponsByUser(List<String> myCouponIdList);
}
