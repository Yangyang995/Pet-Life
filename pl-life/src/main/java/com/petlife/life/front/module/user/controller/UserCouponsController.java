package com.petlife.life.front.module.user.controller;

import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.life.front.module.user.domain.vo.CouponVO;
import com.petlife.life.front.module.user.service.IUserCouponsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user/userCoupons")
@Tag(name = "用户优惠券接口")
public class UserCouponsController {

    @Autowired
    private IUserCouponsService userCouponsService;

    @PostMapping("/seckillFosterCoupon")
    @Operation(summary = "抢购优惠券")
    public ResponseDTO<String> seckillFosterCoupon(@RequestParam Long couponId) {
        return userCouponsService.seckillFosterCoupon(couponId);
    }

    @GetMapping("/available")
    @Operation(summary = "查询可用优惠券")
    public ResponseDTO<List<CouponVO>> getAvailableCoupons(@RequestParam Long orderNo) {
        Long userId = UserHolder.getUser().getId();
        return userCouponsService.getAvailableCoupons(userId, orderNo);
    }
}
