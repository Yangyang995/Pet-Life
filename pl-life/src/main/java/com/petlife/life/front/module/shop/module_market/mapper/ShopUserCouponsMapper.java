package com.petlife.life.front.module.shop.module_market.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petlife.life.front.module.shop.module_market.domain.entity.ShopUserCouponsEntity;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ShopUserCouponsMapper extends BaseMapper<ShopUserCouponsEntity> {

    // 批量删除优惠券(用户端)
    int deleteBatchByIds(List<String> myCouponIdList);
}
