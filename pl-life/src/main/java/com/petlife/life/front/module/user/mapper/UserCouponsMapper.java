package com.petlife.life.front.module.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petlife.life.front.module.user.domain.entity.UserCoupons;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserCouponsMapper extends BaseMapper<UserCoupons> {



//获取用户商铺部分的优惠券ids
@Select("select id from user_coupons where user_id = #{id} and coupons_type = 1 and status = 0")
    List<Long> getUserShopCouponIds(Long id);
}
