package com.petlife.life.front.module.shop.module_market.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petlife.life.front.module.shop.module_market.domain.entity.ShopCouponsEntity;
import com.petlife.life.front.module.shop.module_market.domain.form.ShopCouponForm;
import com.petlife.life.front.module.shop.module_market.domain.form.UserCouponForm;
import com.petlife.life.front.module.shop.module_market.domain.vo.ShopCouponVO;
import com.petlife.life.front.module.shop.module_market.domain.vo.UserCouponVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ShopCouponsMapper extends BaseMapper<ShopCouponsEntity> {

    // 获取商品适用的优惠券列表
    List<UserCouponVO> getCouponsList(@Param("childTypeId") Long childTypeId,
                                      @Param("parentTypeId") Long parentTypeId,
                                      @Param("userId") Long userId,
                                      @Param("shopId") String shopId);

    // 获取优惠券列表（商户端）
    IPage<ShopCouponVO> getCouponListByShop(Page<ShopCouponVO> page, ShopCouponForm form, Long shopId);

    // 软删除优惠券
    @Update("update t_shop_coupons set is_deleted = 1,deleted_time = now() where id = #{couponId}")
    int deleteByCouponId(String couponId);

    // 获取优惠券详情（用户端）
    UserCouponVO getUserCouponVOById(String couponId);

    // 获取优惠券详情（商户端）
    ShopCouponVO getShopCouponVOById(String couponId);

    // 获取用户我的优惠券列表
    IPage<UserCouponVO> getMyCouponsByUser(Page<UserCouponVO> page, Long userId, UserCouponForm form);
}
