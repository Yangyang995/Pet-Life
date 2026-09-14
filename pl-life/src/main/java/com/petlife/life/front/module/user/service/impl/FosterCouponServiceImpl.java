package com.petlife.life.front.module.user.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.life.front.module.user.domain.entity.FosterCoupon;
import com.petlife.life.front.module.user.mapper.FosterCouponMapper;
import com.petlife.life.front.module.user.service.IFosterCouponService;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Service
@Primary
public class FosterCouponServiceImpl extends ServiceImpl<FosterCouponMapper, FosterCoupon> implements IFosterCouponService {
}
