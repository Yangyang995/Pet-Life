package com.petlife.life.front.module.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.user.domain.entity.UserCoupons;
import com.petlife.life.front.module.user.domain.vo.CouponVO;

import java.util.List;

public interface IUserCouponsService extends IService<UserCoupons> {
    ResponseDTO<String> seckillFosterCoupon(Long couponId);

//    ResponseDTO<String> createUserCoupons(Long couponId);

    ResponseDTO<List<CouponVO>> getAvailableCoupons(Long userId, Long orderNo);
}
