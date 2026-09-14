package com.petlife.life.front.listener;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.petlife.life.front.module.file.service.MinIoService;
import com.petlife.life.front.module.user.domain.Form.FosterOrdersForm;
import com.petlife.life.front.module.user.domain.entity.*;
import com.petlife.life.front.module.user.enums.couponStatusEnum;
import com.petlife.life.front.module.user.mapper.FosterOrderAdditionalServicesMapper;
import com.petlife.life.front.module.user.mapper.FosterOrdersMapper;
import com.petlife.life.front.module.user.service.IFosterCouponService;
import com.petlife.life.front.module.user.service.IUserCouponsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;


@Slf4j
@Component
public class PayStatusListener {

    @Autowired
    private IUserCouponsService userCouponsService;
    @Autowired
    private FosterOrdersMapper fosterOrdersMapper;
    @Autowired
    private FosterOrderAdditionalServicesMapper  fosterOrderAdditionalServicesMapper;
    @Autowired
    private IFosterCouponService fosterCouponService;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @RabbitListener(bindings = @QueueBinding(
            value=@Queue(name="seckill.status.queue1",
                    durable = "true",
                    arguments = @Argument(name = "x-queue-mode", value = "lazy") // 开启惰性队列
            ),
            exchange = @Exchange(name="seckill.direct1"),
            key = "seckill.success1"
    ))
    @Transactional
    public void listenSeckillStatus(SeckillMessage message) {
        // 1. 从消息中获取用户ID、优惠券ID
        Long userId = message.getUserId();
        Long couponId = message.getCouponId();
        log.info("收到秒杀消息，userId:{}, couponId:{}", userId, couponId);

        // ========== 2. 业务级幂等：双重校验，绝对防重 ==========
        // 2.1 校验用户是否已拥有该优惠券（防重复创建订单）
        LambdaQueryWrapper<UserCoupons> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(UserCoupons::getUserId, userId)
                .eq(UserCoupons::getCouponsId, couponId)
                .eq(UserCoupons::getStatus, 0)
                .eq(UserCoupons::getCouponsType, 2);
        UserCoupons existCoupon = userCouponsService.getOne(checkWrapper);
        if (existCoupon != null) {
            log.info("用户{}已拥有优惠券{}，无需重复创建", userId, couponId);
            return;
        }

        // 2.2 校验优惠券DB库存是否充足（防超卖，兜底校验）
        FosterCoupon fosterCoupon = fosterCouponService.getById(couponId);
        if (fosterCoupon == null || fosterCoupon.getStock() <= 0) {
            log.error("优惠券{}库存不足，回滚Redis库存，userId:{}", couponId, userId);
            // 回滚Redis库存，保证数据一致
            stringRedisTemplate.opsForValue().increment("foster:coupon:" + couponId, 1);
            stringRedisTemplate.opsForSet().remove("foster:order:" + couponId, userId.toString());
            return;
        }

        // ========== 3. 执行核心业务：扣DB库存 + 创建用户优惠券 ==========
        // 3.1 扣减数据库库存（乐观锁，防并发超卖）
        LambdaUpdateWrapper<FosterCoupon> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(FosterCoupon::getId, couponId)
                .gt(FosterCoupon::getStock, 0) // 乐观锁：库存>0才允许扣减
                .setSql("stock = stock - 1");  // 原子扣减，避免并发问题
        boolean updateSuccess = fosterCouponService.update(updateWrapper);

        if (!updateSuccess) {
            log.error("优惠券{}库存扣减失败，回滚Redis库存，userId:{}", couponId, userId);
            // 扣减失败：回滚Redis库存
            stringRedisTemplate.opsForValue().increment("foster:coupon:" + couponId, 1);
            stringRedisTemplate.opsForSet().remove("foster:order:" + couponId, userId.toString());
            return;
        }

        // 3.2 创建用户优惠券订单
        UserCoupons userCoupons = new UserCoupons();
        userCoupons.setUserId(userId);
        userCoupons.setCouponsId(couponId);
        userCoupons.setCouponsType(2);
        userCoupons.setStatus(couponStatusEnum.UNUSED); // 设置为未使用
        userCouponsService.save(userCoupons);

        log.info("秒杀成功，用户{}抢到优惠券{}", userId, couponId);
    }

    @RabbitListener(bindings = @QueueBinding(
            value=@Queue(name="foster_reserve_queue1",
                    durable = "true",
                    arguments = @Argument(name = "x-queue-mode", value = "lazy") // 开启惰性队列
            ),
            exchange = @Exchange(name="foster.reserve.direct1"),
            key="foster.reserve.key1"
    ))
    @Transactional
    public void handleFosterReserve(FosterReserveMessage message) {
        log.debug("收到寄养预约消息：{}", message);
        long orderNo = message.getOrderNo();
        try {
            log.info("开始处理寄养预约异步任务，订单号：{}", orderNo);

            // 幂等校验
            LambdaQueryWrapper<FosterOrders> checkWrapper = new LambdaQueryWrapper<>();
            checkWrapper.eq(FosterOrders::getOrderNo, orderNo);
            if (fosterOrdersMapper.selectCount(checkWrapper) > 0) {
                log.warn("订单已存在，跳过处理，订单号：{}", orderNo);
                return;
            }

            // ===================== 1. 异步保存主订单 =====================
            FosterOrders fosterOrders = new FosterOrders();
            fosterOrders.setOrderNo(orderNo);
            fosterOrders.setUserId(message.getUserId());
            fosterOrders.setProviderId(message.getProviderId());
            fosterOrders.setServiceId(message.getServiceId());
            fosterOrders.setPetType(message.getPetType());
            fosterOrders.setPetName(message.getPetName());
            fosterOrders.setStartDate(message.getStartDate());
            fosterOrders.setEndDate(message.getEndDate());
            fosterOrders.setTotalDays(message.getTotalDays());
            fosterOrders.setDailyPrice(message.getDailyPrice());
            fosterOrders.setTotalAmount(message.getTotalAmount());
            fosterOrders.setSpecialRequirements(message.getSpecialRequirements());
            fosterOrders.setEmergencyPhone(message.getEmergencyPhone());
            fosterOrders.setPictureUrl(message.getPictureUrl());
            fosterOrders.setUserNotes(message.getUserNotes());
            fosterOrders.setOrderStatus(1); // 1-待支付
            fosterOrders.setCreateTime(LocalDateTime.now());
            fosterOrders.setUpdateTime(LocalDateTime.now());
            fosterOrdersMapper.insert(fosterOrders);

            // ===================== 2. 异步创建子订单 =====================
            List<Long> additionalServiceId = message.getAdditionalServiceId();
            if (additionalServiceId != null && !additionalServiceId.isEmpty()) {
                for (Long id : additionalServiceId) {
                    FosterOrderAdditionalServices fos = new FosterOrderAdditionalServices();
                    fos.setOrderNo(orderNo);
                    fos.setAdditionalServiceId(id);
                    fos.setCreateTime(LocalDateTime.now());
                    fosterOrderAdditionalServicesMapper.insert(fos);
                }
            }

            log.info("寄养预约异步任务处理完成，订单号：{}", orderNo);
        } catch (Exception e) {
            log.error("处理寄养预约异步任务失败，订单号：{}", orderNo, e);
            throw new RuntimeException("处理寄养预约异步任务失败", e);
        }
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name="foster.order.queue1",
                    durable = "true",
                    arguments = @Argument(name = "x-queue-mode", value = "lazy") // 开启惰性队列
            ),
            exchange = @Exchange(name="foster.order.direct1"),
            key = "foster.order.key1"
    ))
    @Transactional
    public void handleFosterOrder(FosterOrderMessage message) {
        long orderNo = message.getOrderNo();
        long userId = message.getUserId();
        //幂等校验
        LambdaQueryWrapper<FosterOrders> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(FosterOrders::getOrderNo, orderNo)
                .eq(FosterOrders::getUserId, userId)
                .eq(FosterOrders::getOrderStatus, 1) // 仅锁定状态为1的订单
                .last("for update"); //添加for update行锁！
        FosterOrders fosterOrders = fosterOrdersMapper.selectOne(checkWrapper);
        if (fosterOrders == null) {
            log.info("订单{}状态非1或不存在，无需处理", orderNo);
            return;
        }
        fosterOrders.setOrderStatus(2);
        fosterOrders.setUpdateTime(LocalDateTime.now());
        fosterOrdersMapper.updateById(fosterOrders);
    }
}
