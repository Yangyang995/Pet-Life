package com.petlife.life.front.module.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.base.common.util.SimpleRedisLock;
import com.petlife.life.front.module.user.domain.entity.FosterCoupon;
import com.petlife.life.front.module.user.domain.entity.FosterOrders;
import com.petlife.life.front.module.user.domain.entity.SeckillMessage;
import com.petlife.life.front.module.user.domain.entity.UserCoupons;
import com.petlife.life.front.module.user.domain.vo.CouponVO;
import com.petlife.life.front.module.user.domain.vo.UserVO;
import com.petlife.life.front.module.user.enums.couponStatusEnum;
import com.petlife.life.front.module.user.mapper.FosterCouponMapper;
import com.petlife.life.front.module.user.mapper.FosterOrdersMapper;
import com.petlife.life.front.module.user.mapper.UserCouponsMapper;
import com.petlife.life.front.module.user.service.IFosterCouponService;
import com.petlife.life.front.module.user.service.IUserCouponsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
@Primary
@Slf4j
public class UserCouponsServiceImpl extends ServiceImpl<UserCouponsMapper, UserCoupons> implements IUserCouponsService {

    @Autowired
    private IFosterCouponService fosterCouponService;
    @Autowired
    private UserCouponsMapper userCouponsMapper;
    @Autowired
    private FosterCouponMapper fosterCouponMapper;
    @Autowired
    private FosterOrdersMapper fosterOrdersMapper;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private RabbitTemplate rabbitTemplate;



    private static final DefaultRedisScript<Long> SECKILL_SCRIPT;
    static {
        SECKILL_SCRIPT = new DefaultRedisScript<>();
        SECKILL_SCRIPT.setLocation(new ClassPathResource("seckill.lua"));
        SECKILL_SCRIPT.setResultType(Long.class);
    }


    @Override
    public ResponseDTO<String> seckillFosterCoupon(Long couponId) {
        Long userId = UserHolder.getUser().getId();
        // 1. 校验优惠券是否存在
        FosterCoupon fosterCoupon = fosterCouponService.getById(couponId);
        if (fosterCoupon == null) {
            return ResponseDTO.fail("优惠券不存在");
        }
        // 2. 判断秒杀是否开始
        if (fosterCoupon.getSeckillStartTime().isAfter(LocalDateTime.now())) {
            return ResponseDTO.fail("秒杀未开始");
        }
        // 3. 判断秒杀是否结束
        if (fosterCoupon.getSeckillEndTime().isBefore(LocalDateTime.now())) {
            return ResponseDTO.fail("秒杀已结束");
        }
        // 4. 执行lua脚本
        Long result = stringRedisTemplate.execute(SECKILL_SCRIPT,
                Collections.emptyList(),
                couponId.toString(), userId.toString());
        int intResult = result.intValue();
        if(intResult!=0){
            return ResponseDTO.fail(intResult==1?"库存不足":"不允许重复下单");
        }
//        fosterCoupon.setStock(fosterCoupon.getStock() - 1);
//        fosterCouponService.updateById(fosterCoupon); // 更新数据库库存  在异步消息队列中更新

        // 5. 秒杀成功：发送消息到RabbitMQ（异步处理后续业务）
        SeckillMessage message = new SeckillMessage();
        message.setUserId(userId);
        message.setCouponId(couponId);
        try {
            rabbitTemplate.convertAndSend(
                    "seckill.direct1",   // 交换机名称
                    "seckill.success1",  // RoutingKey
                    message,             // 消息体
                    //设置消息持久化属性
                    msg -> {
                        MessageProperties props = msg.getMessageProperties();
                        // 设置消息为持久化模式（deliveryMode=2）
                        props.setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                        return msg;
                    }
            );
        } catch (Exception e) {
            return ResponseDTO.fail("秒杀失败");
        }
        return ResponseDTO.success("秒杀成功");
    }


//    @Override
//    public ResponseDTO<String> seckillFosterCoupon(Long couponId) {
//        // 1. 校验优惠券是否存在
//        FosterCoupon fosterCoupon = fosterCouponService.getById(couponId);
//        if (fosterCoupon == null) {
//            return ResponseDTO.fail("优惠券不存在");
//        }
//        // 2. 判断秒杀是否开始
//        if (fosterCoupon.getSeckillStartTime().isAfter(LocalDateTime.now())) {
//            return ResponseDTO.fail("秒杀未开始");
//        }
//        // 3. 判断秒杀是否结束
//        if (fosterCoupon.getSeckillEndTime().isBefore(LocalDateTime.now())) {
//            return ResponseDTO.fail("秒杀已结束");
//        }
//        // 4. 判断库存是否充足
//        if (fosterCoupon.getStock() <= 0) {
//            return ResponseDTO.fail("库存不足");
//        }
//        Long userId = UserHolder.getUser().getId();
//        //创建锁对象
//        SimpleRedisLock lock = new SimpleRedisLock("seckill"+userId,stringRedisTemplate);
//        //获取锁
//        boolean isLock = lock.tryLock(10);
//        if (!isLock) {
//            return ResponseDTO.fail("不允许重复下单");
//        }
//
//
//
//        try {
//            //获取代理对象（事务）
//            IUserCouponsService proxy = (IUserCouponsService) AopContext.currentProxy();
//            return proxy.createUserCoupons(couponId);
//        } finally {
//            //释放锁
//            lock.unlock();
//        }
//
//    }

//    @Transactional
//    public ResponseDTO<String> createUserCoupons(Long couponId) {
//        //一人一单
//        Long userId = UserHolder.getUser().getId();
//            long count = query().eq("user_id", userId).eq("coupons_id", couponId).count();
//            if (count > 0) {
//                return ResponseDTO.fail("您已购买过该优惠券");
//            }
//            // 5. 扣减库存
//            boolean b = fosterCouponService.update()
//                    .setSql("stock = stock - 1")
//                    .eq("id", couponId).gt("stock", 0)
//                    .update();
//            if (!b) {
//                return ResponseDTO.fail("库存不足");
//            }
//            UserCoupons userCoupons = new UserCoupons();
//            userCoupons.setUserId(userId);
//            userCoupons.setCouponsId(couponId);
//            userCoupons.setCouponsType(2);
//            userCoupons.setStatus(couponStatusEnum.UNUSED);
//            save(userCoupons);
//            return ResponseDTO.success("购买成功");
//        }

    @Override
    public ResponseDTO<List<CouponVO>> getAvailableCoupons(Long userId, Long orderNo) {
        //获取订单金额
        LambdaQueryWrapper<FosterOrders> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FosterOrders::getOrderNo, orderNo);
        FosterOrders fosterOrders = fosterOrdersMapper.selectOne(queryWrapper);
        if (fosterOrders == null) {
            return ResponseDTO.fail("订单不存在");
        }
        BigDecimal orderAmount = fosterOrders.getTotalAmount();
        //查询用户已领取、未使用的优惠券
        List<UserCoupons> userCoupons = userCouponsMapper.selectList(new QueryWrapper<UserCoupons>()
                .eq("user_id", userId)
                .eq("status", 0) // 0=未使用
                .eq("coupons_type", 2) // 2=宠物寄养型（只显示寄养可用的券）
        );
        //筛选“满足规则”的优惠券（未过期、订单金额≥最小使用金额）
        LocalDateTime now = LocalDateTime.now();
        List<CouponVO> availableCoupons = new ArrayList<>();
        for (UserCoupons uc : userCoupons) {
            FosterCoupon coupon = fosterCouponMapper.selectById(uc.getCouponsId());
            if (coupon == null) continue;

            // 校验：未过期 + 订单金额≥最小使用金额
            boolean isInValidTime = now.isAfter(coupon.getBeginTime()) && now.isBefore(coupon.getEndTime());
            boolean isMeetMinAmount = orderAmount.compareTo(coupon.getMinAmount()) >= 0;

            if (isInValidTime && isMeetMinAmount) {
                // 转成VO返回给前端（包含优惠券ID、标题、抵扣金额等）
                CouponVO vo = new CouponVO();
                vo.setCouponId(coupon.getId());
                vo.setTitle(coupon.getTitle());
                vo.setDiscountValue(coupon.getDiscountValue()); // 抵扣金额
                vo.setMinAmount(coupon.getMinAmount()); // 最小使用金额
                availableCoupons.add(vo);
            }
        }
        return ResponseDTO.success(availableCoupons);

    }
}
