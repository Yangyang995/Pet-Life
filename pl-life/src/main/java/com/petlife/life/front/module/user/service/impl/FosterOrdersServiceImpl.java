package com.petlife.life.front.module.user.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.base.common.util.RedisIdWorker;
import com.petlife.base.common.util.RegexUtils;
import com.petlife.base.constant.SystemConstant;
import com.petlife.life.front.module.file.service.MinIoService;
import com.petlife.life.front.module.foster.domain.entity.FosterProviderEntity;
import com.petlife.life.front.module.foster.mapper.FosterProviderMapper;
import com.petlife.life.front.module.user.domain.Form.FosterOrdersForm;
import com.petlife.life.front.module.user.domain.entity.*;
import com.petlife.life.front.module.user.domain.vo.FosterOrderDetailVO;
import com.petlife.life.front.module.user.domain.vo.FosterOrderListVO;
import com.petlife.life.front.module.user.domain.vo.PayFosterOrdersVO;
import com.petlife.life.front.module.user.enums.OrderStatusEnum1;
import com.petlife.life.front.module.user.enums.couponStatusEnum;
import com.petlife.life.front.module.user.mapper.*;
import com.petlife.life.front.module.user.service.IFosterOrdersService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Slf4j
@Service
@Primary
public class FosterOrdersServiceImpl extends ServiceImpl<FosterOrdersMapper, FosterOrders> implements IFosterOrdersService {

    private static final Logger logger = LoggerFactory.getLogger(FosterOrdersServiceImpl.class);


    @Autowired
    private RedisIdWorker redisIdWorker;
    @Autowired
    private FosterServicesMapper fosterServicesMapper;
    @Autowired
    private FosterAdditionalServicesMapper fosterAdditionalServicesMapper;
    @Autowired
    private FosterOrderAdditionalServicesMapper fosterOrderAdditionalServicesMapper;
    @Autowired
    private UserCouponsMapper userCouponsMapper;
    @Autowired
    private FosterCouponMapper fosterCouponMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private FosterOrdersMapper fosterOrdersMapper;
    @Autowired
    private FosterProviderMapper fosterProviderMapper;
    @Autowired
    private MinIoService minIoService;
    @Autowired
    private RabbitTemplate rabbitTemplate;
    @Autowired
    private AuthRecordMapper authRecordMapper;



    @Override
    @Transactional
    public ResponseDTO<Map<String, Object>> reserveFoster(FosterOrdersForm fosterOrdersForm) {
        // ===================== 1. 核心同步校验逻辑（必须实时返回） =====================
        Long userId = UserHolder.getUser().getId();
        if (userId == null) {
            return ResponseDTO.fail("用户未登录");
        }
        Long serviceId = fosterOrdersForm.getServiceId();
        if (serviceId == null) {
            return ResponseDTO.fail("服务ID不能为空");
        }
        // 校验服务是否存在
        FosterServices fosterServices = fosterServicesMapper.selectById(serviceId);
        if (fosterServices == null) {
            return ResponseDTO.fail("服务不存在");
        }
        // 校验紧急电话
        String emergencyPhone = fosterOrdersForm.getEmergencyPhone();
        if (emergencyPhone == null || emergencyPhone.isEmpty()) {
            return ResponseDTO.fail("紧急联系电话不能为空");
        }
        if (RegexUtils.isPhoneInvalid(emergencyPhone)) {
            return ResponseDTO.fail("手机号格式不正确！");
        }
        LambdaQueryWrapper<FosterOrders> qw = new LambdaQueryWrapper<>();
        qw.eq(FosterOrders::getServiceId, fosterServices.getId())
                .in(FosterOrders::getOrderStatus,1,2);
        long count =  fosterOrdersMapper.selectCount(qw);
        if(count>=fosterServices.getMaxPets()){
            return ResponseDTO.fail("服务已预约满");
        }
        //自己不能预约自己的服务
        LambdaQueryWrapper<FosterProviderEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FosterProviderEntity::getId, fosterServices.getProviderId());
        FosterProviderEntity fosterProviderEntity = fosterProviderMapper.selectOne(queryWrapper);
        if(fosterProviderEntity.getCreateBy().equals(userId)) {
            return ResponseDTO.fail("不能预约自己的服务");
        }
        // 校验寄养时间
        Date startDate = fosterOrdersForm.getStartDate();
        Date endDate = fosterOrdersForm.getEndDate();
        LocalDate startLocalDate = startDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate endLocalDate = endDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        long totalDays = ChronoUnit.DAYS.between(startLocalDate, endLocalDate) + 1;
        if (totalDays > SystemConstant.MAX_STAY_DAYS) {
            return ResponseDTO.fail("寄养时间不能超过" + SystemConstant.MAX_STAY_DAYS + "天");
        }
        // 上传图片
        List<String> pictureUrl = new ArrayList<>();
        List<MultipartFile> pictureUrlList = fosterOrdersForm.getPictureUrlList();
        if (pictureUrlList != null && !pictureUrlList.isEmpty()) {
            for (MultipartFile file : pictureUrlList) {
                if (!minIoService.isAllowedFile(file, "picture")) {
                    throw new RuntimeException("文件格式不正确: " + file.getOriginalFilename());
                }
                if (file.getSize() > SystemConstant.MAX_PICTURE_SIZE) {
                    throw new RuntimeException("文件大小超出限制: " + file.getOriginalFilename());
                }
                String uploadUrl = minIoService.uploadFile(file);
                pictureUrl.add(uploadUrl);
            }
        }
        // 校验重复预约
        LambdaQueryWrapper<FosterOrders> repeatQueryWrapper = new LambdaQueryWrapper<>();
        repeatQueryWrapper
                .eq(FosterOrders::getUserId, userId)
                .eq(FosterOrders::getServiceId, serviceId)
                .eq(FosterOrders::getProviderId, fosterServices.getProviderId())
                .eq(FosterOrders::getPetType, fosterOrdersForm.getPetType())
                .eq(FosterOrders::getPetName, fosterOrdersForm.getPetName())
                .in(FosterOrders::getOrderStatus, 1, 2)
                .apply("(start_date <= {0} AND end_date >= {1})",
                        fosterOrdersForm.getEndDate(),
                        fosterOrdersForm.getStartDate());
        FosterOrders repeatOrder = fosterOrdersMapper.selectOne(repeatQueryWrapper);
        if (repeatOrder != null) {
            return ResponseDTO.fail("您已预约过该服务，无法重复预约");
        }
        // 校验附加服务（仅校验存在性，不计算价格）
        List<Long> additionalServiceId = fosterOrdersForm.getAdditionalServiceId();
        if (additionalServiceId != null && !additionalServiceId.isEmpty()) {
            for (Long id : additionalServiceId) {
                FosterAdditionalServices additionalService = fosterAdditionalServicesMapper.selectById(id);
                if (additionalService == null) {
                    return ResponseDTO.fail("附加服务不存在");
                }
            }
        }

        // ===================== 2. 组装订单基础信息（同步生成订单号） =====================
        long orderNo = redisIdWorker.nextId("foster");
        // 计算总金额（同步计算，保证用户实时看到）
        BigDecimal additionalPrice = BigDecimal.ZERO;
        if (additionalServiceId != null && !additionalServiceId.isEmpty()) {
            for (Long id : additionalServiceId) {
                FosterAdditionalServices additionalService = fosterAdditionalServicesMapper.selectById(id);
                additionalPrice = additionalPrice.add(additionalService.getPrice());
            }
        }
        BigDecimal totalAmount = fosterServices.getBasePrice()
                .multiply(BigDecimal.valueOf(totalDays))
                .add(additionalPrice);

        // ===================== 3. 封装异步消息并发送到MQ =====================
        FosterReserveMessage message = new FosterReserveMessage();
        // 基础订单信息
        message.setOrderNo(orderNo);
        message.setUserId(userId);
        message.setProviderId(fosterServices.getProviderId());
        message.setServiceId(serviceId);
        message.setPetType(fosterOrdersForm.getPetType());
        message.setPetName(fosterOrdersForm.getPetName());
        message.setStartDate(startDate);
        message.setEndDate(endDate);
        message.setTotalDays((int) totalDays);
        message.setDailyPrice(fosterServices.getBasePrice());
        message.setTotalAmount(totalAmount);
        message.setSpecialRequirements(fosterOrdersForm.getSpecialRequirements());
        message.setEmergencyPhone(emergencyPhone);
        message.setUserNotes(fosterOrdersForm.getUserNotes());
        // 异步处理参数
        message.setAdditionalServiceId(additionalServiceId);
        message.setPictureUrl(JSONUtil.toJsonStr(pictureUrl));

        // 发送消息到RabbitMQ（异步处理文件上传、订单保存、子订单创建）
        try {
            log.info("发送寄养预约消息，订单号：{}", orderNo);
            rabbitTemplate.convertAndSend(
                    "foster.reserve.direct1",  // 交换机名称
                    "foster.reserve.key1",       // 路由键
                    message,                     // 消息体
                    //设置消息持久化属性
                    msg -> {
                        MessageProperties props = msg.getMessageProperties();
                        // 设置消息为持久化模式（deliveryMode=2）
                        props.setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                        return msg;
                    }
            );
        } catch (Exception e) {
            //log.error("发送寄养预约消息失败，订单号：{}", orderNo, e);
            return ResponseDTO.fail("预约请求提交失败，请重试");
        }

        // ===================== 4. 同步返回结果（无需等待异步处理完成） =====================
        Map<String, Object> map = new HashMap<>();
        map.put("orderNo", String.valueOf(orderNo));
        map.put("totalAmount", totalAmount);
        return ResponseDTO.success("预约请求已提交，订单正在处理中", map);
    }


    @Override
    @Transactional
    public ResponseDTO<String> payFosterOrders(PayFosterOrdersVO payFosterOrdersVO) {
        Long orderNo = payFosterOrdersVO.getOrderNo();
        Long couponId = payFosterOrdersVO.getCouponId();
        Long userId = UserHolder.getUser().getId();

        //校验订单
        LambdaQueryWrapper<FosterOrders> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FosterOrders::getOrderNo, orderNo);
        FosterOrders fosterOrders = getOne(queryWrapper);
        if (fosterOrders == null) {
            return ResponseDTO.fail("订单不存在");
        }
        if(!fosterOrders.getOrderStatus().equals(1)) {
            return ResponseDTO.fail("订单状态无法支付");
        }
        LambdaQueryWrapper<FosterServices> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FosterServices::getId,fosterOrders.getServiceId());
        FosterServices fosterServices = fosterServicesMapper.selectOne(wrapper);
        if (fosterServices == null) {
            return ResponseDTO.fail("服务不存在");
        }
        BigDecimal orderTotal = fosterOrders.getTotalAmount();

        //处理优惠券（如果选择）
        BigDecimal discount = BigDecimal.ZERO;
        UserCoupons userCoupon = null;
        FosterCoupon coupon = null;
        if (couponId != null) {
            //校验用户是否拥有该未使用的券
            userCoupon = userCouponsMapper.selectOne(new QueryWrapper<UserCoupons>()
                    .eq("user_id", userId)
                    .eq("coupons_id", couponId)
                    .eq("status", 0)
                    .eq("coupons_type", 2)
            );
            if (userCoupon == null){
                return ResponseDTO.fail("优惠券不存在或已使用");
            }
            //校验优惠券有效性
            coupon = fosterCouponMapper.selectById(couponId);
            if (coupon == null) {
                return ResponseDTO.fail("优惠券不存在");
            }
            LocalDateTime now = LocalDateTime.now();
            if (now.isBefore(coupon.getBeginTime()) || now.isAfter(coupon.getEndTime())) {
                return ResponseDTO.fail("优惠券已过期/未生效");
            }
            if (orderTotal.compareTo(coupon.getMinAmount()) < 0) {
                return ResponseDTO.fail("订单金额未达优惠券门槛");
            }
            //计算抵扣金额（最多抵扣订单金额）
            discount = coupon.getDiscountValue();
            if (discount.compareTo(orderTotal) > 0) discount = orderTotal;
        }
        //计算实际支付金额并扣减余额
        BigDecimal actualPay = orderTotal.subtract(discount);
        User user = userMapper.selectById(userId);
        if (actualPay.compareTo(BigDecimal.ZERO) > 0 && user.getBalance().compareTo(actualPay) < 0) {
            return ResponseDTO.fail("余额不足，需支付：" + actualPay);
        }
        // 扣减余额
        if (actualPay.compareTo(BigDecimal.ZERO) > 0) {
            user.setBalance(user.getBalance().subtract(actualPay));
            userMapper.updateById(user);
        }
        //对应商家余额增加
        FosterProviderEntity fosterProviders = fosterProviderMapper.selectById(fosterOrders.getProviderId());
        if (fosterProviders == null) {
            return ResponseDTO.fail("商家不存在");
        }
        User user1 = userMapper.selectById(fosterProviders.getCreateBy());
        if (user1 == null) {
            return ResponseDTO.fail("商家用户不存在");
        }
        // 商家余额增加
        user1.setBalance(user1.getBalance().add(orderTotal));
        userMapper.updateById(user1);
        //更新优惠券状态（已使用）
        if (couponId != null && userCoupon != null && coupon != null) {
            //标记用户优惠券为已使用
            userCoupon.setStatus(couponStatusEnum.USED); // 1=已使用
            userCoupon.setUsedTime(LocalDateTime.now());
            userCouponsMapper.updateById(userCoupon);

        }
        FosterOrderMessage fosterOrderMessage = new FosterOrderMessage();
        fosterOrderMessage.setOrderNo(orderNo);
        fosterOrderMessage.setUserId(user.getId());
        //发消息到MQ
        try {
            rabbitTemplate.convertAndSend(
                    "foster.order.direct1",
                    "foster.order.key1",
                    fosterOrderMessage,
                    msg->{
                        MessageProperties props = msg.getMessageProperties();
                        props.setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                        return msg;
                    }
            );
        } catch (Exception e) {
            return ResponseDTO.fail("支付失败");
        }
        return ResponseDTO.success("支付成功");
    }

    @Override
    public ResponseDTO<FosterOrderDetailVO> getFosterOrdersDetails(Long userId, Long orderNo) {
        // 1. 查询订单主表（并校验订单归属当前用户）
        LambdaQueryWrapper<FosterOrders> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FosterOrders::getOrderNo, orderNo);
        FosterOrders order = getOne(queryWrapper);
        if (order == null) {
            return ResponseDTO.fail("订单不存在");
        }
        boolean isUser=false;
        LambdaQueryWrapper<FosterProviderEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FosterProviderEntity::getCreateBy, userId);
        FosterProviderEntity provider = fosterProviderMapper.selectOne(wrapper);
        isUser = Objects.equals(order.getUserId(), userId);
        Long providerId = null;
        if (provider != null) {
            providerId = provider.getId();
        }
        boolean isProvider = Objects.equals(order.getProviderId(), providerId);
        if (!isUser && !isProvider) {
            return ResponseDTO.fail("无权限查看该订单");
        }
        // 2. 封装订单基本信息
        FosterOrderDetailVO detailVO = new FosterOrderDetailVO();
        BeanUtils.copyProperties(order, detailVO);
        // 转换状态为描述（如2→“进行中”）
        detailVO.setOrderStatusDesc(OrderStatusEnum1.getDescByCode(order.getOrderStatus()));
        // 3. 查询基础服务信息（关联foster_services表）
        FosterServices service = fosterServicesMapper.selectById(order.getServiceId());
        if (service != null) {
            detailVO.setServiceName(service.getTitle()); // 服务名称
        }
        // 4. 查询宠物信息（关联pet表）
        detailVO.setPetType(order.getPetType());
        detailVO.setPetName(order.getPetName()); // 宠物名称
        // 5. 查询寄养家庭信息（关联foster_provider表）
        FosterProviderEntity fosterProvider = fosterProviderMapper.selectById(order.getProviderId());
        if (fosterProvider != null) {
            detailVO.setFosterProviderName(fosterProvider.getName()); // 寄养方家庭名称
            detailVO.setFosterProviderType(fosterProvider.getProviderType()); // 寄养家庭类型
        }
        // 6. 查询寄养方信息（关联user表）
        LambdaQueryWrapper<AuthRecord>qw = new LambdaQueryWrapper<>();
        if (fosterProvider != null) {
            qw.eq(AuthRecord::getUserId, fosterProvider.getCreateBy());
        }
        AuthRecord authRecord = authRecordMapper.selectOne(qw);
        if (authRecord != null) {
            detailVO.setProviderName(authRecord.getRealName()); // 寄养方名称
            detailVO.setProviderAvatar(authRecord.getAvatar()); // 寄养方联系头像
        }
        LambdaQueryWrapper<User>qw1 = new LambdaQueryWrapper<>();
        if (fosterProvider != null) {
            qw1.eq(User::getId, fosterProvider.getCreateBy());
        }
        User user = userMapper.selectOne(qw1);
        if (user != null) {
            detailVO.setProviderPhone(user.getPhone()); // 寄养方联系电话
        }
        // 7. 查询附加服务列表（关联foster_order_additional_services + foster_additional_services）
        List<FosterOrderAdditionalServices> orderAdditionalServices = fosterOrderAdditionalServicesMapper.selectList(
                new QueryWrapper<FosterOrderAdditionalServices>().eq("order_no", order.getOrderNo())
        );
        List<FosterOrderDetailVO.AdditionalServiceVO> additionalServiceVOs = new ArrayList<>();
        for (FosterOrderAdditionalServices oas : orderAdditionalServices) {
            FosterAdditionalServices additionalService = fosterAdditionalServicesMapper.selectById(oas.getAdditionalServiceId());
            if (additionalService != null) {
                FosterOrderDetailVO.AdditionalServiceVO vo = new FosterOrderDetailVO.AdditionalServiceVO();
                vo.setServiceName(additionalService.getTitle());
                vo.setPrice(additionalService.getPrice());
                additionalServiceVOs.add(vo);
            }
        }
        detailVO.setAdditionalServices(additionalServiceVOs);
        return ResponseDTO.success(detailVO);

    }

    @Override
    public ResponseDTO<PageResult<FosterOrderListVO>> userOrderList(Long userId, Integer pageNum, Integer pageSize) {
        if (userId == null) {
            return ResponseDTO.fail("用户未登录");
        }
        // 1. 构建分页对象
        Page<FosterOrders> page = new Page<>(pageNum, pageSize);

        // 2. 查询当前用户的订单
        Page<FosterOrders> orderPage = fosterOrdersMapper.selectPage(page,
                new LambdaQueryWrapper<FosterOrders>()
                        .eq(FosterOrders::getUserId, userId)
                        .orderByDesc(FosterOrders::getCreateTime)
        );
        // 3. 转换为VO（关联基础服务名称）
        IPage<FosterOrderListVO> voPage = orderPage.convert(order -> {
            FosterOrderListVO vo = new FosterOrderListVO();
            BeanUtils.copyProperties(order, vo);
            // 关联基础服务名称
            FosterServices service = fosterServicesMapper.selectById(order.getServiceId());
            if (service != null) {
                vo.setServiceName(service.getTitle());
            }
            // 转换订单状态为描述
            vo.setOrderStatusDesc(OrderStatusEnum1.getDescByCode(order.getOrderStatus()));
            return vo;
        });
        return ResponseDTO.success(PageResult.of(
                voPage.getCurrent(),
                voPage.getSize(),
                voPage.getTotal(),
                voPage.getPages(),
                voPage.getRecords()
        ));
    }

    @Override
    public ResponseDTO<PageResult<FosterOrderListVO>> fosterOrdersList(Long userId, Integer pageNum, Integer pageSize) {
        if (userId == null) {
            return ResponseDTO.fail("用户未登录");
        }
        // 1. 构建分页对象
        Page<FosterOrders> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<FosterProviderEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FosterProviderEntity::getCreateBy, userId);
        FosterProviderEntity provider = fosterProviderMapper.selectOne(queryWrapper);
        if (provider == null) {
            return ResponseDTO.fail("用户未注册寄养服务提供方");
        }
        Long providerId = provider.getId();
        // 2. 查询当前寄养方的订单
        Page<FosterOrders> orderPage = fosterOrdersMapper.selectPage(page,
                new LambdaQueryWrapper<FosterOrders>()
                        .eq(FosterOrders::getProviderId, providerId)
                        .orderByDesc(FosterOrders::getCreateTime)
        );
        if (orderPage.getRecords().isEmpty()) {
            return ResponseDTO.okMsg("寄养方暂无订单");
        }
        // 3. 转换为VO（关联基础服务名称）
        IPage<FosterOrderListVO> voPage = orderPage.convert(order -> {
            FosterOrderListVO vo = new FosterOrderListVO();
            BeanUtils.copyProperties(order, vo);
            // 关联基础服务名称
            FosterServices service = fosterServicesMapper.selectById(order.getServiceId());
            if (service != null) {
                vo.setServiceName(service.getTitle());
            }
            // 转换订单状态为描述
            vo.setOrderStatusDesc(OrderStatusEnum1.getDescByCode(order.getOrderStatus()));
            return vo;
        });
        return ResponseDTO.success(PageResult.of(
                voPage.getCurrent(),
                voPage.getSize(),
                voPage.getTotal(),
                voPage.getPages(),
                voPage.getRecords()
        ));
    }

    @Override
    public ResponseDTO<String> finishOrder(Long userId, Long orderNo) {
        if (userId == null) {
            return ResponseDTO.fail("用户未登录");
        }
        LambdaQueryWrapper<FosterProviderEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FosterProviderEntity::getCreateBy, userId);
        FosterProviderEntity provider = fosterProviderMapper.selectOne(queryWrapper);
        if (provider == null) {
            return ResponseDTO.fail("用户未注册寄养服务提供方");
        }
        Long providerId = provider.getId();
        LambdaQueryWrapper<FosterOrders> queryWrapper1 = new LambdaQueryWrapper<>();
        queryWrapper1.eq(FosterOrders::getOrderNo, orderNo)
                .eq(FosterOrders::getProviderId, providerId);
        FosterOrders order = getOne(queryWrapper1);
        if (order == null) {
            return ResponseDTO.fail("订单不存在或无权限操作");
        }
        // 2. 校验订单状态
        Integer orderStatus = order.getOrderStatus();
        if (!orderStatus.equals(2)) {
            return ResponseDTO.fail("当前订单状态不支持完成");
        }
        // 3. 更新订单状态
        order.setOrderStatus(3);
        order.setUpdateTime(LocalDateTime.now());
        updateById(order);
        return ResponseDTO.success("订单完成");
    }

    @Override
    @Transactional
    public ResponseDTO<String> applyRefund(Long userId, Long orderNo) {
        // 1. 校验订单是否存在+归属当前用户
        LambdaQueryWrapper<FosterOrders> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FosterOrders::getOrderNo, orderNo)
                .eq(FosterOrders::getUserId, userId);
        FosterOrders order = getOne(queryWrapper);
        if (order == null) {
            return ResponseDTO.fail("订单不存在或无权限操作");
        }
        // 2. 校验订单状态
        Integer orderStatus = order.getOrderStatus();
        if (!orderStatus.equals(2)) {
            return ResponseDTO.fail("当前订单状态不支持退款");
        }
        //校验是否过了退款时间
        if (order.getStartDate().before(new Date())) {
            return ResponseDTO.fail("已过退款时间，无法申请退款");
        }
        // 3. 计算退款金额
        BigDecimal refundAmount = order.getTotalAmount();
        // 4. 回退用户余额
        User user = userMapper.selectById(userId);
        if (user == null) {
            return ResponseDTO.fail("用户不存在");
        }
        user.setBalance(user.getBalance().add(refundAmount));
        userMapper.updateById(user);
        // 5. 扣减商家余额
        FosterProviderEntity provider = fosterProviderMapper.selectById(order.getProviderId());
        if (provider == null) {
            return ResponseDTO.fail("商家不存在");
        }
        User merchantUser = userMapper.selectById(provider.getCreateBy());
        if (merchantUser == null) {
            return ResponseDTO.fail("商家用户不存在");
        }
        merchantUser.setBalance(merchantUser.getBalance().subtract(refundAmount));
        userMapper.updateById(merchantUser);
        // 6. 更新订单状态
        order.setOrderStatus(5);
        order.setUpdateTime(LocalDateTime.now());
        updateById(order);
        return ResponseDTO.success("退款申请成功，稍后到账");
    }


    @Override
    public ResponseDTO<Map<String, Object>> orderTrend(Long providerId) {
        if (providerId == null) {
            return ResponseDTO.fail("提供方ID不能为空");
        }
        LambdaQueryWrapper<FosterOrders> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FosterOrders::getProviderId, providerId)
                .in(FosterOrders::getOrderStatus, 2,3);
        long total = fosterOrdersMapper.selectCount(queryWrapper);
        if (total == 0) {
            return ResponseDTO.okMsg("暂无订单数据");
        }
        List<FosterOrders> fosterOrders = fosterOrdersMapper.selectList(queryWrapper);
        Map<String, Object> result = new HashMap<>();
        long totalAmount = 0;
        for (FosterOrders fosterOrder : fosterOrders) {
            totalAmount += fosterOrder.getTotalAmount().longValue();
        }
        LambdaQueryWrapper<FosterOrders> queryWrapper1 = new LambdaQueryWrapper<>();
        queryWrapper1.eq(FosterOrders::getProviderId, providerId)
                .eq(FosterOrders::getOrderStatus, 3);
        long totalFinished = fosterOrdersMapper.selectCount(queryWrapper1);
        double finished= (double) totalFinished /total;

        //近七天日期和每日收入
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime sevenDaysAgo = now.minusDays(6);

        QueryWrapper<FosterOrders> qw7Day = new QueryWrapper<>();
        qw7Day.eq("provider_id", providerId)
                .in("order_status", 2, 3)
                .ge("create_time", sevenDaysAgo)
                .groupBy("DATE_FORMAT(create_time, '%Y-%m-%d')")
                .select(
                        "DATE_FORMAT(create_time, '%Y-%m-%d') as date",
                        "SUM(total_amount) as income"
                )
                .orderByAsc("DATE_FORMAT(create_time, '%Y-%m-%d')");

        List<Map<String, Object>> dayList = fosterOrdersMapper.selectMaps(qw7Day);

        // 处理成连续7天（没收入补0）
        List<String> dateList = new ArrayList<>();
        List<Long> incomeList = new ArrayList<>();
        Map<String, Long> dayMap = new HashMap<>();

        for (Map<String, Object> map : dayList) {
            String date = (String) map.get("date");
            Long income = ((BigDecimal) map.get("income")).longValue();
            dayMap.put(date, income);
        }

        // 生成连续7天
        for (int i = 6; i >= 0; i--) {
            String date = now.minusDays(i).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            dateList.add(date);
            incomeList.add(dayMap.getOrDefault(date, 0L));
        }
        result.put("totalAmount", totalAmount);
        result.put("totalOrders", total);
        result.put("finished", String.format("%.2f", finished * 100) + "%");
        result.put("dateList", dateList);
        result.put("incomeList", incomeList);
        return ResponseDTO.success(result);
    }

}