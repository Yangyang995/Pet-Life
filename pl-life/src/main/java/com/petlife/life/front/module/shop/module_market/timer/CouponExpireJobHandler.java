package com.petlife.life.front.module.shop.module_market.timer;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.petlife.life.front.module.shop.module_market.domain.entity.ShopUserCouponsEntity;
import com.petlife.life.front.module.shop.module_market.mapper.ShopUserCouponsMapper;
import com.petlife.life.front.module.user.enums.couponStatusEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * <p>
 * CouponExpireJobHandler
 * </p>
 * 用户优惠券过期状态定时任务处理器
 *
 * @author han
 * @Date 2026/4/15
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class CouponExpireJobHandler {

       private final ShopUserCouponsMapper shopUserCouponsMapper;

    /**
     * 定时更新过期的用户优惠券状态
     *
     * 执行时间：每天凌晨2点执行
     * Cron表达式：0 0 2 * * ?
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void updateExpiredCouponStatus() {

        log.info("========== 开始执行用户优惠券过期状态更新任务 ==========");

        try {
            LocalDateTime now = LocalDateTime.now();

            // 查询所有未使用且已过期的优惠券
            LambdaQueryWrapper<ShopUserCouponsEntity> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(ShopUserCouponsEntity::getStatus, couponStatusEnum.UNUSED)
                        .lt(ShopUserCouponsEntity::getExpireTime, now)
                        .eq(ShopUserCouponsEntity::getIsDeleted, 0);

            long expiredCount = shopUserCouponsMapper.selectCount(queryWrapper);

            if (expiredCount == 0) {
                log.info("没有需要更新的过期优惠券");
                return;
            }

            log.info("发现 {} 张已过期的优惠券，开始更新状态...", expiredCount);

            // 批量更新过期优惠券的状态
            LambdaUpdateWrapper<ShopUserCouponsEntity> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(ShopUserCouponsEntity::getStatus, couponStatusEnum.UNUSED)
                         .lt(ShopUserCouponsEntity::getExpireTime, now)
                         .eq(ShopUserCouponsEntity::getIsDeleted, 0)
                         .set(ShopUserCouponsEntity::getStatus, couponStatusEnum.EXPIRED)
                         .set(ShopUserCouponsEntity::getUpdateTime, now);

            int updateResult = shopUserCouponsMapper.update(null, updateWrapper);

            log.info("========== 优惠券过期状态更新任务执行完成，共更新 {} 张优惠券 ==========", updateResult);

        } catch (Exception e) {
            log.error("优惠券过期状态更新任务执行异常", e);
        }
    }
}
