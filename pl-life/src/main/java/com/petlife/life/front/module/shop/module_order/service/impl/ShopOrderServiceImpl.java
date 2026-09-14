package com.petlife.life.front.module.shop.module_order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.base.message.domain.form.MessageSendForm;
import com.petlife.life.front.module.shop.module_market.mapper.ShopCouponsMapper;
import com.petlife.life.front.module.shop.module_order.config.OrderRabbitMQConfig;
import com.petlife.life.front.module.shop.module_order.domain.dto.InventoryDeductMessage;
import com.petlife.life.front.module.shop.module_order.domain.dto.PaymentSuccessMessage;
import com.petlife.life.front.module.shop.module_order.domain.entity.ShopOrderEntity;
import com.petlife.life.front.module.shop.module_order.domain.entity.ShopOrderItemEntity;
import com.petlife.life.front.module.shop.module_order.domain.entity.ShopOrderRefundEntity;
import com.petlife.life.front.module.shop.module_order.domain.entity.UserAddressEntity;
import com.petlife.life.front.module.shop.module_order.domain.form.*;
import com.petlife.life.front.module.shop.module_order.domain.vo.OrderListVO;
import com.petlife.life.front.module.shop.module_order.domain.vo.RefundApplyVO;
import com.petlife.life.front.module.shop.module_order.domain.vo.ShopOrderVO;
import com.petlife.life.front.module.shop.module_order.enums.PayStatusEnum;
import com.petlife.life.front.module.shop.module_order.enums.RefundStatusEnum;
import com.petlife.life.front.module.shop.module_order.enums.RefundTypeEnum;
import com.petlife.life.front.module.shop.module_order.enums.ShopOrderStatusEnum;
import com.petlife.life.front.module.shop.module_order.mapper.ShopOrderItemMapper;
import com.petlife.life.front.module.shop.module_order.mapper.ShopOrderMapper;
import com.petlife.life.front.module.shop.module_order.mapper.ShopOrderRefundMapper;
import com.petlife.life.front.module.shop.module_order.mapper.UserAddressManageMapper;
import com.petlife.life.front.module.shop.module_order.service.IShopOrderService;
import com.petlife.life.front.module.shop.module_order.z_inventory.domain.InventoryDeductResult;
import com.petlife.life.front.module.shop.module_order.z_inventory.service.SkuInventoryService;
import com.petlife.life.front.module.shop.module_order.util.SnowflakeIdGenerator;
import com.petlife.life.front.module.shop.module_product.domain.entity.ProductEntity;
import com.petlife.life.front.module.shop.module_product.domain.entity.ShopCartEntity;
import com.petlife.life.front.module.shop.module_product.domain.entity.ShopEntity;
import com.petlife.life.front.module.shop.module_product.domain.entity.SkuEntity;
import com.petlife.life.front.module.shop.module_product.enums.ProductStatusEnum;
import com.petlife.life.front.module.shop.module_product.enums.SkuStatusEnum;
import com.petlife.life.front.module.shop.module_product.mapper.*;
import com.petlife.life.front.module.user.domain.entity.User;
import com.petlife.life.front.module.user.domain.vo.UserVO;
import com.petlife.life.front.module.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import static com.petlife.base.common.code.ShopErrorCode.*;
import static com.petlife.base.common.code.UserErrorCode.LOGIN_STATE_INVALID;
import static com.petlife.base.common.code.UserErrorCode.PARAM_ERROR;
import static com.petlife.base.common.util.PageUtil.convert2PageResult;
import static com.petlife.base.message.constant.MessageTypeEnum.PERSONAL_NOTICE;
import static com.petlife.life.front.module.shop.module_order.enums.PurchaseTypeEnum.CART_BUY;
import static com.petlife.life.front.module.shop.module_order.enums.PurchaseTypeEnum.NOW_BUY;
import static com.petlife.life.front.module.shop.module_order.enums.ShopOrderStatusEnum.REFUNDING;
import static com.petlife.life.front.module.shop.module_product.enums.SelectStatusEnum.NOT_SELECT;
import static java.time.LocalDateTime.now;


/**
 * <p>
 * ShopOrderServiceImpl
 * </p>
 * 订单服务实现类
 * @author han
 * @Date 2026/3/26 17:29
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ShopOrderServiceImpl extends ServiceImpl<ShopOrderMapper, ShopOrderEntity> implements IShopOrderService {

    private final ShopOrderMapper shopOrderMapper;
    private final ShopOrderItemMapper shopOrderItemMapper;
    private final UserAddressManageMapper userAddressManageMapper;
    private final ProductMapper productMapper;
    private final ShopCartMapper shopCartMapper;
    private final SkuMapper skuMapper;
    private final ShopCouponsMapper shopCouponsMapper;
    private final SkuInventoryService skuInventoryService;
    private final RedisTemplate<String, Object> redisTemplate;
    private final RabbitTemplate rabbitTemplate;
    private final UserMapper userMapper;
    private final ShopMapper shopMapper;
    private final ShopOrderRefundMapper shopOrderRefundMapper;

    // ========== 幂等性相关常量 ==========
    private static final String ORDER_IDEMPOTENT_KEY_PREFIX = "order:idempotent:";
    private static final int ORDER_IDEMPOTENT_EXPIRE_SECONDS = 3600; // 1 小时

    // ========== 订单自动关闭相关常量 ==========
    private static final int ORDER_AUTO_CLOSE_MINUTES = 120; // 订单自动关闭时间（分钟）

    // ========== 支付相关常量 ==========
    private static final String PAYMENT_LOCK_KEY_PREFIX = "payment:lock:";
    private static final int PAYMENT_LOCK_SECONDS = 10; // 支付锁10秒，防止重复支付


    /*
     * 创建订单
     * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> createOrder(OrderCreateForm form) {
        List<String> orderSnList = new ArrayList<>();
        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if (user == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        // ========== 幂等性校验 ==========
        String idempotentKey = buildIdempotentKey(user.getId(), form);
        Boolean isFirstRequest = redisTemplate.opsForValue().setIfAbsent(
                idempotentKey,
                "PROCESSING",
                ORDER_IDEMPOTENT_EXPIRE_SECONDS,
                TimeUnit.SECONDS
        );
        if (Boolean.FALSE.equals(isFirstRequest)) {
            log.warn("重复的订单请求，userId: {}, form: {}", user.getId(), form);
            return ResponseDTO.fail("请勿重复提交订单");
        }

        try {
            // 校验购买方式
            if (form.getPurchaseType() == null) {
                return ResponseDTO.error(PURCHASE_TYPE_EMPTY, PURCHASE_TYPE_EMPTY.getMsg());
            }

            // 校验收货地址  如果用户没有填写收货地址：1.如果用户有默认地址，则使用默认地址；2.如果用户没有默认地址，则提示用户填写收货地址
            // 如果用户填写了收货地址，则校验收货地址是否存在且属于当前用户
            if (form.getAddressId() == null) {
                // 获取用户的默认收货地址
                UserAddressEntity address = userAddressManageMapper.selectOne(new QueryWrapper<UserAddressEntity>()
                        .eq("user_id", user.getId())
                        .eq("is_default", 1));
                if (address == null) {
                    return ResponseDTO.fail("请选择您的收货地址");
                }
                form.setAddressId(String.valueOf(address.getId()));
            } else {
                UserAddressEntity address = userAddressManageMapper.selectById(form.getAddressId());
                if (address == null || !address.getUserId().equals(user.getId())) {
                    return ResponseDTO.error(ADDRESS_NOT_EXIST, ADDRESS_NOT_EXIST.getMsg());
                }
            }

            // 如果是购物车购买:为购物车中的每个商品创建购买订单
            if (form.getPurchaseType().getValue() == 1) {
                if (form.getCartIds() == null || form.getCartIds().isEmpty()) {
                    return ResponseDTO.error(CART_ITEMS_EMPTY, CART_ITEMS_EMPTY.getMsg());
                }
                // 获取购物车选中的商品
                List<ShopCartEntity> cartItems = shopCartMapper.getCartItems(form.getCartIds(), user.getId());
                if (cartItems == null || cartItems.isEmpty()) {
                    return ResponseDTO.error(CART_ITEMS_NOT_EXIST, CART_ITEMS_NOT_EXIST.getMsg());
                }
                //获取购物车商品信息并校验商品状态和库存
                for (ShopCartEntity cartItem : cartItems) {
                    // 为每一个商品创建订单及订单项
                    ResponseDTO<String> isSuccess = createOrderAndOrderItem(cartItem, form);
                    if (isSuccess.getData().equals("FALSE")) {
                        return ResponseDTO.error(ORDER_CREATE_FAILED, ORDER_CREATE_FAILED.getMsg());
                    }
                    orderSnList.add(isSuccess.getData());
                }
            }

            // 立即购买商品
            else if (form.getPurchaseType().getValue() == 2) {
                if (form.getProductId() == null || form.getProductId().isEmpty()) {
                    return ResponseDTO.fail("请选择购买的商品");
                }
                // 获取商品信息并校验商品状态
                ProductEntity product = productMapper.selectById(form.getProductId());
                if (product == null || product.getStatus() != ProductStatusEnum.SHELVES) {
                    return ResponseDTO.fail("商品不存在或已被下架");
                }
                // 获取商品购买数量并校验库存
                int quantity = form.getQuantity() != null ? form.getQuantity() : 1;
                if (quantity <= 0) {
                    return ResponseDTO.error(QUANTITY_INVALID, QUANTITY_INVALID.getMsg());
                }
                if (quantity > product.getStock()) {
                    return ResponseDTO.error(QUANTITY_EXCEEDS_STOCK, QUANTITY_EXCEEDS_STOCK.getMsg());
                }
                // 获取商品sku信息并校验商品状态和库存
                SkuEntity sku = skuMapper.selectById(form.getSkuId());
                if (sku == null || sku.getStatus() != SkuStatusEnum.SHELVES) {
                    return ResponseDTO.fail("商品sku不存在或已被下架");
                }
                // 校验购买sku数量是否超过库存
                if (quantity > sku.getStock()) {
                    return ResponseDTO.error(QUANTITY_EXCEEDS_STOCK, QUANTITY_EXCEEDS_STOCK.getMsg());
                }

                // ========== 预扣库存 ==========
                String orderNo = SnowflakeIdGenerator.getOrderNo();
                InventoryDeductResult deductResult = skuInventoryService.deductInventory(
                        sku.getSkuId(),
                        quantity,
                        orderNo,
                        300 // 锁定 5 分钟
                );
                if (!deductResult.getSuccess()) {
                    if (Boolean.FALSE.equals(deductResult.getAvailable())) {
                        return ResponseDTO.error(QUANTITY_EXCEEDS_STOCK, "库存不足，请减少购买数量");
                    } else {
                        return ResponseDTO.error(ORDER_CREATE_FAILED, "库存预扣失败，请重试");
                    }
                }


                // TODO 处理商品的优惠券
                double discount = handleCoupons(form.getCouponIds(), product.getId());
                // 获取订单信息
                // 总金额/支付金额
                BigDecimal totalAmount = BigDecimal.valueOf(product.getCurrentPrice() * quantity - discount);
                // 运费（暂时设为 0，后续可根据地址和商品重量计算）
                BigDecimal freightAmount = BigDecimal.ZERO;
                // 创建订单信息
                ShopOrderEntity shopOrder = new ShopOrderEntity();
                shopOrder.setOrderSn(orderNo)
                        .setUserId(user.getId())
                        .setOrderStatus(ShopOrderStatusEnum.WAIT_PAY)
                        .setPayStatus(PayStatusEnum.WAIT_PAY)
                        .setAddressId(Long.valueOf(form.getAddressId()))
                        .setTotalAmount(totalAmount)
                        .setPayAmount(totalAmount)
                        .setFreightAmount(freightAmount)
                        .setDiscountAmount(BigDecimal.valueOf(discount))
                        .setPayType(form.getPayType())
                        .setOrderRemark(form.getOrderRemark())
                        .setCreateTime(now())
                        // 设置订单过期时间（30 分钟后）
                        .setExpireTime(now().plusMinutes(ORDER_AUTO_CLOSE_MINUTES))
                        .setUpdateTime(now());

                // 插入订单主表
                int isInserted = shopOrderMapper.insert(shopOrder);
                if (isInserted <= 0) {
                    // 回滚库存
                    skuInventoryService.releaseLockedInventory(sku.getSkuId(), orderNo);
                    return ResponseDTO.error(ORDER_CREATE_FAILED, ORDER_CREATE_FAILED.getMsg());
                }
                // 创建订单商品信息
                ShopOrderItemEntity shopOrderItem = new ShopOrderItemEntity();
                shopOrderItem.setOrderId(shopOrder.getId())
                        .setOrderSn(shopOrder.getOrderSn())
                        .setProductId(product.getId())
                        .setProductName(product.getTitle())
                        .setProductPic(product.getMainImage())
                        .setSkuId(sku.getSkuId())
                        .setSpecText(sku.getSpecText())
                        .setPrice(BigDecimal.valueOf(product.getCurrentPrice()))
                        .setQuantity(quantity)
                        .setTotalPrice(BigDecimal.valueOf(product.getCurrentPrice() * quantity))
                        .setCreateTime(now())
                        .setUpdateTime(now());
                int isInserted2 = shopOrderItemMapper.insert(shopOrderItem);
                if (isInserted2 <= 0) {
                    // 回滚库存和订单
                    shopOrderMapper.deleteByOrderId(shopOrder.getId());
                    skuInventoryService.releaseLockedInventory(sku.getSkuId(), orderNo);
                    return ResponseDTO.error(ORDER_ITEM_CREATE_FAILED, ORDER_ITEM_CREATE_FAILED.getMsg());
                }

                // ========== 发送延迟消息（30 分钟后关闭订单）==========
                // sendOrderCloseDelayMessage(orderNo, 30 * 60);

                orderSnList.add(orderNo);
            }

        } catch (Exception e) {
            // 删除幂等标记
            redisTemplate.delete(idempotentKey);
            return ResponseDTO.error(ORDER_CREATE_FAILED, ORDER_CREATE_FAILED.getMsg());
        }

        return ResponseDTO.success("请进行支付!", "您的订单号：" + orderSnList);
    }

    /*
     * 创建订单：通过购物车购买商品
     * 为购物车中选中的商品创建订单和订单项
     * */
    private ResponseDTO<String> createOrderAndOrderItem(ShopCartEntity cartItem, OrderCreateForm form) {
        String orderSn = null;
        // 获取商品基本信息
        String productId = String.valueOf(cartItem.getProductId());
        String userId = String.valueOf(cartItem.getUserId());
        String skuId = String.valueOf(cartItem.getSkuId());

        if (productId == null || productId.isEmpty()) {
            return ResponseDTO.fail("您的购物车暂时没有商品");
        }
        // 获取商品信息并校验商品状态
        ProductEntity product = productMapper.selectById(productId);
        if (product == null || product.getStatus() != ProductStatusEnum.SHELVES) {
            return ResponseDTO.fail("商品不存在或已被下架");
        }
        // 获取商品购买数量并校验库存
        int quantity = cartItem.getQuantity() != null ? cartItem.getQuantity() : 1;
        if (quantity <= 0) {
            return ResponseDTO.error(QUANTITY_INVALID, QUANTITY_INVALID.getMsg());
        }
        if (quantity > product.getStock()) {
            return ResponseDTO.error(QUANTITY_EXCEEDS_STOCK, QUANTITY_EXCEEDS_STOCK.getMsg());
        }
        // 获取商品sku信息并校验商品状态和库存
        SkuEntity sku = skuMapper.selectById(skuId);
        if (sku == null || sku.getStatus() != SkuStatusEnum.SHELVES) {
            return ResponseDTO.fail("商品sku不存在或已被下架");
        }
        // 校验购买sku数量是否超过库存
        if (quantity > sku.getStock()) {
            return ResponseDTO.error(QUANTITY_EXCEEDS_STOCK, QUANTITY_EXCEEDS_STOCK.getMsg());
        }

        // ========== 预扣库存 ==========
        String orderNo = SnowflakeIdGenerator.getOrderNo();
        orderSn = orderNo;
        InventoryDeductResult deductResult = skuInventoryService.deductInventory(
                sku.getSkuId(),
                quantity,
                orderNo,
                300 //锁定 5 分钟
        );
        if (!deductResult.getSuccess()) {
            if (Boolean.FALSE.equals(deductResult.getAvailable())) {
                return ResponseDTO.error(QUANTITY_EXCEEDS_STOCK, "库存不足");
            } else {
                return ResponseDTO.error(ORDER_CREATE_FAILED, "库存预扣失败");
            }
        }

        // TODO 处理商品的优惠券
        double discount = handleCoupons(form.getCouponIds(), Long.valueOf(productId));
        // 获取订单信息
        // 总金额/支付金额
        BigDecimal totalAmount = BigDecimal.valueOf(cartItem.getPrice() * quantity - discount);
        // 运费（暂时设为 0，后续可根据地址和商品重量计算）
        BigDecimal freightAmount = BigDecimal.ZERO;
        // 创建订单信息
        ShopOrderEntity shopOrder = new ShopOrderEntity();
        shopOrder.setOrderSn(orderNo)
                .setUserId(Long.valueOf(userId))
                .setOrderStatus(ShopOrderStatusEnum.WAIT_PAY)
                .setPayStatus(PayStatusEnum.WAIT_PAY)
                .setAddressId(Long.valueOf(form.getAddressId()))
                .setTotalAmount(totalAmount)
                .setPayAmount(totalAmount)
                .setFreightAmount(freightAmount)
                .setDiscountAmount(BigDecimal.valueOf(discount))
                .setPayType(form.getPayType())
                .setOrderRemark(form.getOrderRemark())
                .setCreateTime(now())
                // 订单过期时间（30 分钟后）
                .setExpireTime(now().plusMinutes(ORDER_AUTO_CLOSE_MINUTES))
                .setUpdateTime(now());
        // 插入订单主表
        int isInserted = shopOrderMapper.insert(shopOrder);
        if (isInserted <= 0) {
            // 回滚库存
            skuInventoryService.releaseLockedInventory(sku.getSkuId(), orderNo);
            return ResponseDTO.ok("FALSE");
        }

        // 创建订单商品信息
        ShopOrderItemEntity shopOrderItem = new ShopOrderItemEntity();
        shopOrderItem.setOrderId(shopOrder.getId())
                .setOrderSn(shopOrder.getOrderSn())
                .setProductId(Long.valueOf(productId))
                .setProductName(product.getTitle())
                .setProductPic(product.getMainImage())
                .setSkuId(Long.valueOf(skuId))
                .setSpecText(sku.getSpecText())
                .setPrice(BigDecimal.valueOf(product.getCurrentPrice()))
                .setQuantity(quantity)
                .setTotalPrice(BigDecimal.valueOf(product.getCurrentPrice() * quantity))
                .setCreateTime(now())
                .setUpdateTime(now());

        int isInserted2 = shopOrderItemMapper.insert(shopOrderItem);
        if (isInserted2 <= 0) {
            // 回滚库存和订单
            shopOrderMapper.deleteByOrderId(shopOrder.getId());
            skuInventoryService.releaseLockedInventory(sku.getSkuId(), orderNo);
            return ResponseDTO.ok("FALSE");
        }

        // ========== 发送延迟消息（30 分钟后关闭订单）==========
        // sendOrderCloseDelayMessage(orderNo, 30 * 60);

        return ResponseDTO.success("TRUE", orderSn);
    }

    /*
     * 构建幂等性 Key
     * */
    private String buildIdempotentKey(Long userId, OrderCreateForm form) {
        // 使用用户 ID + 时间戳（分钟级）+ 随机数作为幂等 key
        String timeKey = now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmm"));
        return ORDER_IDEMPOTENT_KEY_PREFIX + userId + ":" + timeKey + ":" + java.util.UUID.randomUUID().toString().substring(0, 8);
    }

    /*
     * TODO 处理商品的优惠券
     * */
    private double handleCoupons(List<String> couponIds, Long productId) {


        return 0.0;
    }

    /*
     * 发送订单关闭延迟消息
     * @param orderNo 订单号
     * @param delaySeconds 延迟时间（秒）
     * */
    private void sendOrderCloseDelayMessage(String orderNo, int delaySeconds) {
        try {
            // 使用 RabbitMQ 延迟队列
            Map<String, Object> message = new HashMap<>();
            message.put("orderNo", orderNo);
            message.put("type", "CLOSE_ORDER");

            // 发送到延迟队列（需要配置延迟队列插件）
            // rabbitTemplate.convertAndSend("order.delay.exchange", "order.close", message, msg -> {
            //     msg.getMessageProperties().setDelay(delaySeconds * 1000);
            //     return msg;
            // });
            String closeOrderKey = "order:close:" + orderNo;
            redisTemplate.opsForValue().set(closeOrderKey, orderNo, delaySeconds, TimeUnit.SECONDS);

            log.info("订单关闭延迟消息已发送，orderNo: {}, delay: {}s", orderNo, delaySeconds);
        } catch (Exception e) {
            log.error("发送订单关闭延迟消息失败，orderNo: {}", orderNo, e);
        }
    }


    /*
     * 支付订单(立即购买)
     * 目前仅支持模拟支付
     * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> payOrderImmediate(String orderSn) {
        // 校验用户登录
        UserVO user = UserHolder.getUser();
        if (user == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }

        // 防重复支付锁
        String paymentLockKey = PAYMENT_LOCK_KEY_PREFIX + orderSn;
        Boolean isLocked = redisTemplate.opsForValue().setIfAbsent(
                paymentLockKey,
                "PAYING",
                PAYMENT_LOCK_SECONDS,
                TimeUnit.SECONDS
        );
        if (Boolean.FALSE.equals(isLocked)) {
            log.warn("订单正在支付中，请勿重复操作，orderSn: {}", orderSn);
            return ResponseDTO.fail("订单正在处理中，请勿重复支付");
        }

        try {
            // 查询订单
            ShopOrderEntity order = shopOrderMapper.selectOne(
                    new QueryWrapper<ShopOrderEntity>()
                            .eq("order_sn", orderSn)
                            .eq("user_id", user.getId())
            );
            if (order == null) {
                return ResponseDTO.error(ORDER_NOT_EXIST, ORDER_NOT_EXIST.getMsg());
            }

            // 校验订单状态
            if (order.getOrderStatus() != ShopOrderStatusEnum.WAIT_PAY) {
                return ResponseDTO.fail("订单状态不正确，无法支付");
            }
            if (order.getPayStatus() != PayStatusEnum.WAIT_PAY) {
                return ResponseDTO.fail("订单已支付或支付失败");
            }

            // 校验订单是否还在支付时间内

            // 模拟支付（实际应该等待第三方支付回调）
            // 查询用户信息并校验余额
            User userInfo = userMapper.selectById(user.getId());
            if (userInfo == null) {
                return ResponseDTO.fail("用户不存在");
            }

            // 校验余额是否充足
            BigDecimal balance = userInfo.getBalance() != null ? userInfo.getBalance() : BigDecimal.ZERO;
            BigDecimal payAmount = order.getPayAmount();

            if (balance.compareTo(payAmount) < 0) {
                return ResponseDTO.error(BALANCE_NOT_ENOUGH,
                        String.format("余额不足，当前余额：%.2f 元，需支付：%.2f 元",
                                balance.doubleValue(), payAmount.doubleValue()));
            }

            // 扣除用户余额（使用乐观锁）
            int deductResult = userMapper.deductBalance(user.getId(), payAmount);
            if (deductResult <= 0) {
                log.error("余额扣减失败，userId: {}, amount: {}", user.getId(), payAmount);
                return ResponseDTO.error(BALANCE_DEDUCT_FAILED, BALANCE_DEDUCT_FAILED.getMsg());
            }
            log.info("余额扣减成功，userId: {}, 扣减金额: {}, 剩余余额: {}",
                    user.getId(), payAmount, balance.subtract(payAmount));

            // 更新订单状态为已支付
            order.setOrderStatus(ShopOrderStatusEnum.WAIT_DELIVER)  //更新为待发货
                    .setPayStatus(PayStatusEnum.PAID)
                    .setPayTime(now())
                    .setUpdateTime(now());

            int updateResult = shopOrderMapper.updateById(order);
            if (updateResult <= 0) {
                return ResponseDTO.error(ORDER_STATUS_UPDATE_FAILED, ORDER_STATUS_UPDATE_FAILED.getMsg());
            }

            // 真实扣减库存、减少锁定库存并增加销量
            deductInventoryAndIncreaseSales(order.getOrderSn());

            // 发送支付成功消息到 RabbitMQ（解耦后续操作）
            sendPaymentSuccessMessage(order, NOW_BUY.getValue());

            log.info("订单支付成功，orderSn: {}, userId: {}", orderSn, user.getId());
            return ResponseDTO.success("支付成功");

        } catch (Exception e) {
            log.error("订单支付异常，orderSn: {}", orderSn, e);
            return ResponseDTO.error(PAYMENT_FAILED, PAYMENT_FAILED.getMsg());
        } finally {
            // 释放支付锁
            redisTemplate.delete(paymentLockKey);
        }
    }


    /*
     * 支付订单(购物车)
     * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> payOrderCart(List<String> orderSnList) {
        // 校验用户登录
        UserVO user = UserHolder.getUser();
        if (user == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }

        // 参数校验
        if (orderSnList == null || orderSnList.isEmpty()) {
            return ResponseDTO.error(PARAM_ERROR, "订单号列表不能为空");
        }

        // 批量查询订单
        List<ShopOrderEntity> orders = shopOrderMapper.selectList(
                new QueryWrapper<ShopOrderEntity>()
                        .in("order_sn", orderSnList)
                        .eq("user_id", user.getId())
                        .eq("order_status", ShopOrderStatusEnum.WAIT_PAY)
                        .eq("pay_status", PayStatusEnum.WAIT_PAY)
        );
        if (orders == null || orders.isEmpty()) {
            return ResponseDTO.error(ORDER_NOT_EXIST, "没有可支付的订单");
        }

        // 计算总支付金额
        BigDecimal totalPayAmount = orders.stream()
                .map(ShopOrderEntity::getPayAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 查询用户信息并校验余额
        User userInfo = userMapper.selectById(user.getId());
        if (userInfo == null) {
            return ResponseDTO.fail("用户不存在");
        }
        BigDecimal balance = userInfo.getBalance() != null ? userInfo.getBalance() : BigDecimal.ZERO;
        if (balance.compareTo(totalPayAmount) < 0) {
            return ResponseDTO.error(BALANCE_NOT_ENOUGH,
                    String.format("余额不足，当前余额：%.2f 元，需支付：%.2f 元",
                            balance.doubleValue(), totalPayAmount.doubleValue()));
        }
        // 扣除用户余额
        int deductResult = userMapper.deductBalance(user.getId(), totalPayAmount);
        if (deductResult <= 0) {
            log.error("余额扣减失败，userId: {}, amount: {}", user.getId(), totalPayAmount);
            return ResponseDTO.error(BALANCE_DEDUCT_FAILED, BALANCE_DEDUCT_FAILED.getMsg());
        }
        log.info("批量支付余额扣减成功，userId: {}, 订单数: {}, 扣减金额: {}",
                user.getId(), orders.size(), totalPayAmount);

        // 批量更新订单状态
        List<String> successOrderSns = new ArrayList<>();
        List<String> failedOrderSns = new ArrayList<>();
        List<String> paidOrderIds = new ArrayList<>();

        for (ShopOrderEntity order : orders) {
            try {
                order.setOrderStatus(ShopOrderStatusEnum.WAIT_DELIVER)
                        .setPayStatus(PayStatusEnum.PAID)
                        .setPayTime(now())
                        .setUpdateTime(now());

                int updateResult = shopOrderMapper.updateById(order);
                if (updateResult > 0) {
                    successOrderSns.add(order.getOrderSn());
                    paidOrderIds.add(order.getId().toString());

                    // 真实扣减库存、减少锁定库存并增加销量
                    deductInventoryAndIncreaseSales(order.getOrderSn());

                    // 发送支付成功消息
                    sendPaymentSuccessMessage(order, CART_BUY.getValue()); // 购物车购买

                    log.info("订单支付成功，orderSn: {}", order.getOrderSn());
                } else {
                    failedOrderSns.add(order.getOrderSn());
                    log.error("订单状态更新失败，orderSn: {}", order.getOrderSn());
                }
            } catch (Exception e) {
                failedOrderSns.add(order.getOrderSn());
                log.error("订单支付异常，orderSn: {}", order.getOrderSn(), e);
            }
        }

        // 如果有失败的订单，回滚余额（简化处理，实际应该更精细）
        if (!failedOrderSns.isEmpty()) {
            log.warn("部分订单支付失败，orderSn: {}", failedOrderSns);
            // 注意：这里可以选择回滚所有余额，或者只回滚失败订单的金额
            // 为了简化，这里不回滚，由人工处理或补偿机制处理
        }

        // 支付成功后，取消购物车商品选中状态并软删除
        if (!successOrderSns.isEmpty()) {
            unselectAndRemoveCartItemsByOrderIds(paidOrderIds, user.getId());
        }

        // 返回结果
        if (successOrderSns.isEmpty()) {
            return ResponseDTO.error(PAYMENT_FAILED, "所有订单支付失败");
        } else if (!failedOrderSns.isEmpty()) {
            return ResponseDTO.success(
                    String.format("部分支付成功：成功 %d 单，失败 %d 单",
                            successOrderSns.size(), failedOrderSns.size()));
        } else {
            return ResponseDTO.success(
                    String.format("批量支付成功，共 %d 单", successOrderSns.size()));
        }
    }

    /*
     * 根据订单ID列表取消购物车商品选中状态并软删除
     */
    private void unselectAndRemoveCartItemsByOrderIds(List<String> orderIds, Long userId) {
        if (orderIds == null || orderIds.isEmpty()) {
            return;
        }
        try {
            // 查询订单项，获取skuId
            List<ShopOrderItemEntity> orderItems = shopOrderItemMapper.selectList(
                    new QueryWrapper<ShopOrderItemEntity>()
                            .in("order_id", orderIds)
            );

            if (orderItems == null || orderItems.isEmpty()) {
                log.warn("订单项不存在，无法处理购物车，orderIds: {}", orderIds);
                return;
            }

            // 收集需要处理的购物车项ID
            List<Long> cartItemIdsToProcess = new ArrayList<>();

            // 根据每个订单项的skuId查找对应的购物车项
            for (ShopOrderItemEntity item : orderItems) {
                ShopCartEntity cartItem = shopCartMapper.selectOne(
                        new QueryWrapper<ShopCartEntity>()
                                .eq("user_id", userId)
                                .eq("sku_id", item.getSkuId())
                                .eq("is_deleted", 0)
                                .last("LIMIT 1")
                );

                if (cartItem != null) {
                    cartItemIdsToProcess.add(cartItem.getId());
                }
            }

            // 批量处理购物车商品
            if (!cartItemIdsToProcess.isEmpty()) {
                // 第一步：取消选中状态
                LambdaUpdateWrapper<ShopCartEntity> unselectWrapper = new LambdaUpdateWrapper<>();
                unselectWrapper.in(ShopCartEntity::getId, cartItemIdsToProcess)
                        .set(ShopCartEntity::getSelected, NOT_SELECT)
                        .set(ShopCartEntity::getUpdateTime, now());

                int unselectCount = shopCartMapper.update(null, unselectWrapper);
                log.info("支付成功后取消购物车商品选中状态，userId: {}, 取消选中数量: {}", userId, unselectCount);

                // 第二步：软删除购物车商品
                int deleteCount = shopCartMapper.updateBatchByIds(cartItemIdsToProcess);
                log.info("支付成功后软删除购物车商品，userId: {}, 订单数: {}, 删除购物车项数: {}",
                        userId, orderIds.size(), deleteCount);
            }

        } catch (Exception e) {
            log.error("处理购物车商品失败，orderIds: {}, userId: {}", orderIds, userId, e);
            // 处理购物车失败不影响支付流程，仅记录日志
        }
    }

    /*
     * 真实扣减库存、减少锁定库存并增加销量
     * */
    private void deductInventoryAndIncreaseSales(String orderSn) {
        try {
            // 查询订单项
            List<ShopOrderItemEntity> orderItems = shopOrderItemMapper.selectList(
                    new QueryWrapper<ShopOrderItemEntity>()
                            .eq("order_sn", orderSn)
            );
            if (orderItems == null || orderItems.isEmpty()) {
                log.warn("订单项不存在，无法扣减库存，orderSn: {}", orderSn);
                return;
            }

            // 遍历订单项，逐个扣减库存和增加销量
            for (ShopOrderItemEntity item : orderItems) {
                try {
                    Long skuId = item.getSkuId();
                    Integer quantity = item.getQuantity();

                    // 确认库存扣减（减少锁定库存）
                    skuInventoryService.confirmInventoryDeduction(skuId, orderSn);

                    // 增加SKU销量
                    LambdaUpdateWrapper<SkuEntity> updateWrapper = new LambdaUpdateWrapper<>();
                    updateWrapper.eq(SkuEntity::getSkuId, skuId)
                            .setSql("sales = sales + " + quantity)
                            .set(SkuEntity::getUpdateTime, now());

                    int updateCount = skuMapper.update(null, updateWrapper);
                    if (updateCount > 0) {
                        log.info("SKU销量增加成功，skuId: {}, orderSn: {}, quantity: {}, 增加销量: {}",
                                skuId, orderSn, quantity, quantity);
                    } else {
                        log.error("SKU销量增加失败，skuId: {}, orderSn: {}", skuId, orderSn);
                    }

                    // 3. 同步更新商品的总销量（可选）
                    updateProductTotalSales(item.getProductId());

                } catch (Exception e) {
                    log.error("扣减库存或增加销量失败，orderSn: {}, skuId: {}", orderSn, item.getSkuId(), e);
                    // 这里可以添加告警或重试机制
                }
            }

            log.info("订单库存扣减和销量更新完成，orderSn: {}", orderSn);

        } catch (Exception e) {
            log.error("处理订单库存和销量失败，orderSn: {}", orderSn, e);
            // 不抛出异常，避免影响支付流程
        }
    }

    /*
     * 更新商品总销量
     * */
    private void updateProductTotalSales(Long productId) {
        try {
            if (productId == null) {
                return;
            }

            // 查询该商品下所有SKU的销量总和
            LambdaQueryWrapper<SkuEntity> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(SkuEntity::getProductId, productId)
                    .eq(SkuEntity::getIsDeleted, 0);

            List<SkuEntity> skus = skuMapper.selectList(queryWrapper);

            if (skus != null && !skus.isEmpty()) {
                long totalSales = skus.stream()
                        .mapToLong(sku -> sku.getSales() != null ? sku.getSales() : 0L)
                        .sum();

                // 更新商品表的销量字段
                LambdaUpdateWrapper<ProductEntity> productUpdateWrapper = new LambdaUpdateWrapper<>();
                productUpdateWrapper.eq(ProductEntity::getId, productId)
                        .set(ProductEntity::getSales, totalSales)
                        .set(ProductEntity::getUpdateTime, now());

                productMapper.update(null, productUpdateWrapper);
                log.debug("商品总销量更新成功，productId: {}, totalSales: {}", productId, totalSales);
            }

        } catch (Exception e) {
            log.error("更新商品总销量失败，productId: {}", productId, e);
        }
    }

    /**
     * 发送支付成功消息到 RabbitMQ
     */
    private void sendPaymentSuccessMessage(ShopOrderEntity order, Integer purchaseType) {
        try {
            // 构建支付成功消息
            PaymentSuccessMessage paymentMessage = PaymentSuccessMessage.builder()
                    .orderSn(order.getOrderSn())
                    .userId(order.getUserId())
                    .payAmount(order.getPayAmount())
                    .paymentType(order.getPayType() != null ? order.getPayType().name() : "UNKNOWN")
                    .payTime(now())
                    .build();

            // 发送到支付成功交换机
            rabbitTemplate.convertAndSend(
                    OrderRabbitMQConfig.PAYMENT_SUCCESS_EXCHANGE,
                    OrderRabbitMQConfig.PAYMENT_SUCCESS_ROUTING_KEY,
                    paymentMessage
            );

            log.info("支付成功消息已发送，orderNo: {}", order.getOrderSn());

            // 如果是立即购买，发送库存扣减消息
            if (purchaseType != null && purchaseType == 2) {
                sendInventoryDeductMessage(order.getOrderSn(), purchaseType);
            }

            // 发送站内信通知消息
            sendMessageNotification(order);

        } catch (Exception e) {
            log.error("发送支付成功消息失败，orderNo: {}", order.getOrderSn(), e);
            // 注意：这里不抛出异常，避免影响主流程
            // 实际项目中应该有消息补偿机制
        }
    }

    /**
     * 发送库存扣减消息
     */
    private void sendInventoryDeductMessage(String orderNo, Integer purchaseType) {
        try {
            // 查询订单项
            List<ShopOrderItemEntity> orderItems = shopOrderItemMapper.selectList(
                    new QueryWrapper<ShopOrderItemEntity>()
                            .eq("order_sn", orderNo)
            );

            if (orderItems == null || orderItems.isEmpty()) {
                log.warn("订单项不存在，orderNo: {}", orderNo);
                return;
            }

            // 为每个订单项发送库存扣减消息
            for (ShopOrderItemEntity item : orderItems) {
                InventoryDeductMessage deductMessage = InventoryDeductMessage.builder()
                        .orderSn(item.getOrderSn())
                        .skuId(item.getSkuId())
                        .quantity(item.getQuantity())
                        .purchaseType(purchaseType)
                        .build();

                rabbitTemplate.convertAndSend(
                        OrderRabbitMQConfig.INVENTORY_DEDUCT_EXCHANGE,
                        OrderRabbitMQConfig.INVENTORY_DEDUCT_ROUTING_KEY,
                        deductMessage
                );

                log.info("库存扣减消息已发送，orderNo: {}, skuId: {}, quantity: {}",
                        orderNo, item.getSkuId(), item.getQuantity());
            }

        } catch (Exception e) {
            log.error("发送库存扣减消息失败，orderNo: {}", orderNo, e);
        }
    }

    /**
     * 发送站内信通知
     */
    private void sendMessageNotification(ShopOrderEntity order) {
        try {
            MessageSendForm messageDTO = MessageSendForm.builder()
                    .receiverId(order.getUserId())
                    .messageTitle("订单支付成功")
                    .messageContent(String.format("您的订单 %s 已支付成功，金额：%.2f 元",
                            order.getOrderSn(), order.getPayAmount()))
                    .messageType(PERSONAL_NOTICE)
                    .dataId(order.getOrderSn())
                    .build();

            rabbitTemplate.convertAndSend(
                    OrderRabbitMQConfig.MESSAGE_NOTIFY_EXCHANGE,
                    OrderRabbitMQConfig.MESSAGE_NOTIFY_ROUTING_KEY,
                    messageDTO
            );

            log.info("站内信通知消息已发送，orderNo: {}, userId: {}",
                    order.getOrderSn(), order.getUserId());

        } catch (Exception e) {
            log.error("发送站内信通知失败，orderNo: {}", order.getOrderSn(), e);
        }
    }


    /*
     * 获取订单列表
     * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<PageResult<OrderListVO>> getOrderList(OrderListForm orderListForm) {
        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if (user == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }

        Page<OrderListVO> page = new Page<>(orderListForm.getPageNum(), orderListForm.getPageSize());
        IPage<OrderListVO> resultPage = shopOrderMapper.getOrderList(page, user.getId(), orderListForm);

        if (resultPage == null) {
            return ResponseDTO.ok(
                    convert2PageResult(new Page<>(orderListForm.getPageNum(), orderListForm.getPageSize()), null));
        }
        PageResult<OrderListVO> pageResult = PageResult.of(
                resultPage.getCurrent(),
                resultPage.getSize(),
                resultPage.getTotal(),
                resultPage.getPages(),
                resultPage.getRecords());

        return ResponseDTO.ok(pageResult);
    }


    /*
     * 获取订单详情
     * */
    @Override
    public ResponseDTO<ShopOrderVO> getOrderDetail(String orderSn) {
        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if (user == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }

        try {
            // 查询订单详情
            ShopOrderVO orderDetail = shopOrderMapper.getOrderDetail(orderSn, user.getId());

            if (orderDetail == null) {
                return ResponseDTO.error(ORDER_NOT_EXIST, ORDER_NOT_EXIST.getMsg());
            }
            return ResponseDTO.success(orderDetail);

        } catch (Exception e) {
            return ResponseDTO.error(ORDER_QUERY_FAILED, ORDER_QUERY_FAILED.getMsg());
        }
    }


    /*
     * 用户取消订单
     * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> cancelOrderImmediate(String orderSn) {
        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if (user == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }

        try {
            // 查询订单
            ShopOrderEntity order = shopOrderMapper.selectOne(
                    new QueryWrapper<ShopOrderEntity>()
                            .eq("order_sn", orderSn)
                            .eq("user_id", user.getId())
            );

            if (order == null) {
                return ResponseDTO.error(ORDER_NOT_EXIST, ORDER_NOT_EXIST.getMsg());
            }

            // 校验订单状态：只有待付款的订单可以取消
            if (order.getOrderStatus() != ShopOrderStatusEnum.WAIT_PAY) {
                return ResponseDTO.fail("只有待付款的订单可以取消");
            }

            // 查询订单项，获取SKU信息用于释放库存
            ShopOrderItemEntity orderItem = shopOrderItemMapper.selectOne(
                    new QueryWrapper<ShopOrderItemEntity>()
                            .eq("order_sn", orderSn)
            );

            // 取消订单（更新状态为已取消）
            int cancelResult = shopOrderMapper.cancelOrderByOrderSn(orderSn, user.getId());
            if (cancelResult <= 0) {
                log.error("订单取消失败，orderSn: {}, userId: {}", orderSn, user.getId());
                return ResponseDTO.error(ORDER_CANCEL_FAILED, ORDER_CANCEL_FAILED.getMsg());
            }

            // 释放预扣的库存
            if (orderItem != null) {
                try {
                    skuInventoryService.releaseLockedInventory(orderItem.getSkuId(), orderSn);
                    log.info("释放库存成功，orderSn: {}, skuId: {}, quantity: {}",
                            orderSn, orderItem.getSkuId(), orderItem.getQuantity());
                } catch (Exception e) {
                    log.error("释放库存失败，orderSn: {}, skuId: {}", orderSn, orderItem.getSkuId(), e);
                    // 库存释放失败不影响订单取消，记录日志即可
                }
            }

            log.info("订单取消成功，orderSn: {}, userId: {}", orderSn, user.getId());
            return ResponseDTO.success("订单已取消");

        } catch (Exception e) {
            log.error("取消订单异常，orderSn: {}, userId: {}", orderSn, user.getId(), e);
            return ResponseDTO.error(ORDER_CANCEL_FAILED, ORDER_CANCEL_FAILED.getMsg());
        }
    }

    /*
     * 订单取消-购物车购买
     * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> cancelOrderCart(List<String> orderSnList) {
        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if (user == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }

        // 批量取消订单
        for (String orderSn : orderSnList) {
            // 查询订单
            ShopOrderEntity order = shopOrderMapper.selectOne(
                    new QueryWrapper<ShopOrderEntity>()
                            .eq("order_sn", orderSn)
                            .eq("user_id", user.getId())
            );
            if (order == null) {
                return ResponseDTO.error(ORDER_NOT_EXIST, ORDER_NOT_EXIST.getMsg());
            }

            // 校验订单状态：只有待付款的订单可以取消
            if (order.getOrderStatus() != ShopOrderStatusEnum.WAIT_PAY) {
                return ResponseDTO.fail("只有待付款的订单可以取消");
            }

            // 查询订单项，获取SKU信息用于释放库存
            ShopOrderItemEntity orderItem = shopOrderItemMapper.selectOne(
                    new QueryWrapper<ShopOrderItemEntity>()
                            .eq("order_sn", orderSn)
            );
            // 取消订单（更新状态为已取消）
            int cancelResult = shopOrderMapper.cancelOrderByOrderSn(orderSn, user.getId());
            if (cancelResult <= 0) {
                return ResponseDTO.error(ORDER_CANCEL_FAILED, ORDER_CANCEL_FAILED.getMsg());
            }

            // 释放预扣的库存
            if (orderItem != null) {
                skuInventoryService.releaseLockedInventory(orderItem.getSkuId(), orderSn);
            }
        }

        // 返回成功响应
        return ResponseDTO.success("订单已取消");
    }


    /*
     *  商户发货操作
     * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> shipOrder(OrderShipForm orderShipForm) {
        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if (user == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }

        // 校验订单
        ShopOrderEntity order = shopOrderMapper.selectOne(
                new QueryWrapper<ShopOrderEntity>()
                        .eq("order_sn", orderShipForm.getOrderSn())
                        .eq("user_id", user.getId())
        );
        if (order == null) {
            return ResponseDTO.error(ORDER_NOT_EXIST, ORDER_NOT_EXIST.getMsg());
        }
        if (order.getOrderStatus() != ShopOrderStatusEnum.WAIT_DELIVER) {
            return ResponseDTO.error(ORDER_STATUS_ERROR, ORDER_STATUS_ERROR.getMsg());
        }

        // 生成快递单号  快递公司编码+24位
        String deliverySn = SnowflakeIdGenerator.getDeliverySn(orderShipForm.getDeliveryCompany());

        // 设置发货信息
        order.setDeliveryCompany(orderShipForm.getDeliveryCompany())
                .setDeliverySn(deliverySn)
                .setDeliveryTime(now())
                .setOrderStatus(ShopOrderStatusEnum.WAIT_RECEIVE)
                .setShopNote(orderShipForm.getShopNote());
        int isUpdate = shopOrderMapper.updateById(order);
        if (isUpdate <= 0) {
            return ResponseDTO.error(ORDER_DELIVERY_FAILED, ORDER_DELIVERY_FAILED.getMsg());
        }

        return ResponseDTO.success("订单发货成功", "快递单号：" + deliverySn);
    }

    /*
     * 用户确认收货(用户端)
     * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> confirmOrder(String orderSn) {
        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if (user == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }

        try {
            // 查询订单
            ShopOrderEntity order = shopOrderMapper.selectOne(
                    new QueryWrapper<ShopOrderEntity>()
                            .eq("order_sn", orderSn)
                            .eq("user_id", user.getId())
            );

            if (order == null) {
                return ResponseDTO.error(ORDER_NOT_EXIST, ORDER_NOT_EXIST.getMsg());
            }
            // 校验订单是否是当前用户的
            if (!order.getUserId().equals(user.getId())) {
                return ResponseDTO.fail("您没有权限确认收货");
            }

            // 校验订单状态：只有待收货的订单可以确认收货
            if (order.getOrderStatus() != ShopOrderStatusEnum.WAIT_RECEIVE) {
                return ResponseDTO.fail("订单状态不正确，无法确认收货");
            }

            // 更新订单状态为已完成，并记录收货时间
            LocalDateTime receiveTime = now();
            LambdaUpdateWrapper<ShopOrderEntity> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(ShopOrderEntity::getOrderSn, orderSn)
                    .eq(ShopOrderEntity::getUserId, user.getId())
                    .set(ShopOrderEntity::getOrderStatus, ShopOrderStatusEnum.WAIT_COMMENT)
                    .set(ShopOrderEntity::getReceiveTime, receiveTime)
                    .set(ShopOrderEntity::getUpdateTime, receiveTime);

            int updateResult = shopOrderMapper.update(null, updateWrapper);
            if (updateResult <= 0) {
                return ResponseDTO.error(ORDER_RECEIVE_FAILED, ORDER_RECEIVE_FAILED.getMsg());
            }

            // TODO: 可以在这里触发后续操作
            // 1. 发送站内信通知商家
            // 2. 解锁订单评价权限
            // 3. 增加用户积分
            // 4. 发放优惠券等

            return ResponseDTO.success("用户确认收货成功");

        } catch (Exception e) {
            return ResponseDTO.error(ORDER_RECEIVE_FAILED, ORDER_RECEIVE_FAILED.getMsg());
        }

    }


    /*
     * 商户查看订单列表
     * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<PageResult<ShopOrderVO>> getShopOrderList(ShopOrderListForm2 listForm) {
        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if (user == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }

        // 获取当前用户的商铺ID
        ShopEntity shop = shopMapper.selectOne(
                new QueryWrapper<ShopEntity>()
                        .eq("user_id", user.getId())
        );
        if (shop == null) {
            return ResponseDTO.error(SHOP_NOT_EXIST, SHOP_NOT_EXIST.getMsg());
        }

        // 获取当前商铺的订单列表
        Page<ShopOrderVO> page = new Page<>(listForm.getPageNum(), listForm.getPageSize());
        IPage<ShopOrderVO> resultPage = shopOrderMapper.getShopOrderList(page, shop.getId(), listForm);
        if (resultPage == null) {
            return ResponseDTO.ok(
                    convert2PageResult(new Page<>(listForm.getPageNum(), listForm.getPageSize()), null));
        }
        PageResult<ShopOrderVO> pageResult = PageResult.of(
                resultPage.getCurrent(),
                resultPage.getSize(),
                resultPage.getTotal(),
                resultPage.getPages(),
                resultPage.getRecords());

        return ResponseDTO.ok(pageResult);
    }

    /*
     *  商户处理退款（同意/拒绝）
     * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> handleRefund(RefundHandleForm form) {
        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if (user == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        // 获取退款单
        ShopOrderRefundEntity shopOrderRefundEntity = shopOrderRefundMapper.selectById(form.getId());
        if (shopOrderRefundEntity == null) {
            return ResponseDTO.error(REFUND_NOT_EXIST, REFUND_NOT_EXIST.getMsg());
        }
        // 校验退款单是否已经处理过
        if(shopOrderRefundEntity.getRefundStatus() == RefundStatusEnum.APPROVED || shopOrderRefundEntity.getRefundStatus() == RefundStatusEnum.REJECTED) {
            return ResponseDTO.fail("当前退款单已处理");
        }
        // 校验退款单状态
        if (shopOrderRefundEntity.getRefundStatus() != RefundStatusEnum.PENDING) {
            return ResponseDTO.fail("当前退款单状态无法处理");
        }
        // 获取订单
        ShopOrderEntity shopOrderEntity = shopOrderMapper.selectById(shopOrderRefundEntity.getOrderId());
        if (shopOrderEntity == null) {
            return ResponseDTO.error(ORDER_NOT_EXIST, ORDER_NOT_EXIST.getMsg());
        }
        ShopOrderItemEntity shopOrderItemEntity = shopOrderItemMapper.selectById(shopOrderRefundEntity.getOrderItemId());
        // 校验订单是否是该商铺的
        // 获取商铺id
        Long shopId = userMapper.getShopId(user.getId());
        // 根据商品获取商铺id
        Long itemShopId = shopMapper.getShopId(shopOrderItemEntity.getProductId());
        if (!shopId.equals(itemShopId)) {
            return ResponseDTO.fail("订单商品不是该商铺的，无法处理退款");
        }

        // 处理退款单
        // 通过
        if (form.getStatus() == 1) {
            shopOrderRefundEntity.setRefundStatus(RefundStatusEnum.APPROVED)
                    .setReason(form.getShopNote())
                    .setUpdateTime(now());
            int update1 = shopOrderRefundMapper.updateById(shopOrderRefundEntity);

            // 更新订单状态
            shopOrderEntity.setOrderStatus(REFUNDING)
                    .setUpdateTime(now());
            int update2 = shopOrderMapper.updateById(shopOrderEntity);

            if (update1 <= 0 || update2 <= 0) {
                return ResponseDTO.fail("退款处理失败");
            }
        } else {
            // 不通过
            shopOrderRefundEntity.setRefundStatus(RefundStatusEnum.REJECTED)
                    .setReason(form.getShopNote())
                    .setUpdateTime(now());
            int update1 = shopOrderRefundMapper.updateById(shopOrderRefundEntity);

            if (update1 <= 0) {
                return ResponseDTO.fail("退款处理失败");
            }

        }
        return ResponseDTO.success("退款处理成功");
    }

    /*
     * 用户申请退款
     * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> refundApply(RefundApplyForm refundApplyForm) {
        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if (user == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }

        String orderSn = refundApplyForm.getOrderSn();

        // 查询订单
        ShopOrderEntity order = shopOrderMapper.selectOne(
                new QueryWrapper<ShopOrderEntity>()
                        .eq("order_sn", orderSn)
                        .eq("user_id", user.getId())
        );
        if (order == null) {
            return ResponseDTO.error(ORDER_NOT_EXIST, ORDER_NOT_EXIST.getMsg());
        }
        // 获取订单项
        ShopOrderItemEntity shopOrderItemEntity = shopOrderItemMapper.selectOne(
                new QueryWrapper<ShopOrderItemEntity>()
                        .eq("order_id", order.getId())
        );



        // 校验订单状态：只有已支付的订单可以退款
        if (order.getPayStatus() != PayStatusEnum.PAID) {
            return ResponseDTO.fail("订单未支付，无法申请退款");
        }

        // 校验订单状态：只有收到货的订单可以退款
        if (order.getOrderStatus() != ShopOrderStatusEnum.WAIT_COMMENT &&
                order.getOrderStatus() != ShopOrderStatusEnum.COMPLETED) {
            return ResponseDTO.error(ORDER_STATUS_NOT_ALLOW_REFUNDING, ORDER_STATUS_NOT_ALLOW_REFUNDING.getMsg());
        }

        // 校验退款金额
        BigDecimal refundAmount = refundApplyForm.getRefundAmount();
        if (refundAmount == null || refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseDTO.error(PARAM_ERROR, "退款金额必须大于0");
        }
        if (refundAmount.compareTo(order.getPayAmount()) > 0) {
            return ResponseDTO.error(PARAM_ERROR, "退款金额不能超过实付金额");
        }


        // 创建退款单
        ShopOrderRefundEntity shopOrderRefundEntity = new ShopOrderRefundEntity();
        shopOrderRefundEntity.setUserId(user.getId())
                .setOrderId(order.getId())
                .setOrderSn(orderSn)
                .setOrderItemId(shopOrderItemEntity.getId())
                .setRefundType(refundApplyForm.getRefundType())
                .setRefundStatus(RefundStatusEnum.PENDING)
                .setRefundAmount(refundApplyForm.getRefundAmount())
                .setReason(refundApplyForm.getReason())
                .setImages(refundApplyForm.getImages())
                .setCreateTime(now())
                .setUpdateTime(now());
        int insert = shopOrderRefundMapper.insert(shopOrderRefundEntity);
        if (insert <= 0) {
            return ResponseDTO.error(CREATE_REFUND_FAILED, CREATE_REFUND_FAILED.getMsg());
        }

        return ResponseDTO.success("申请退款成功,待商家审核", "这是退款单id：" + shopOrderRefundEntity.getId());
    }


    /*
     * 获取退款单列表（商户端）
     * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<PageResult<RefundApplyVO>> getRefundList(RefundApplyListForm refundApplyListForm) {
        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if (user == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }

        // 获取商户id
        Long shopId = userMapper.getShopId(user.getId());

        Page<RefundApplyVO> page = new Page<>(refundApplyListForm.getCurrent(), refundApplyListForm.getPageSize());
        IPage<RefundApplyVO> resultPage = shopOrderRefundMapper.getRefundList(page, refundApplyListForm, shopId);

        if (resultPage == null) {
            return ResponseDTO.ok(
                    convert2PageResult(new Page<>(refundApplyListForm.getCurrent(), refundApplyListForm.getPageSize()), null));
        }

        PageResult<RefundApplyVO> pageResult = PageResult.of(
                resultPage.getCurrent(),
                resultPage.getSize(),
                resultPage.getTotal(),
                resultPage.getPages(),
                resultPage.getRecords()
        );

        return ResponseDTO.ok(pageResult);
    }

    /*
     *  商户获取退款单详情（商户端）
     * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<RefundApplyVO> getRefundDetail(String refundId) {
        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if (user == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        // 获取退款单
        RefundApplyVO refundApplyVO = shopOrderRefundMapper.getRefundDetail(refundId);
        if (refundApplyVO == null) {
            return ResponseDTO.error(REFUND_NOT_EXIST, REFUND_NOT_EXIST.getMsg());
        }

        return ResponseDTO.ok(refundApplyVO);
    }

    /*
     *  商户收货操作（退款退货）
     * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> shopRefundReceive(String refundId) {
        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if (user == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        // 获取退款单
        ShopOrderRefundEntity shopOrderRefundEntity = shopOrderRefundMapper.selectById(refundId);
        if (shopOrderRefundEntity == null) {
            return ResponseDTO.error(REFUND_NOT_EXIST, REFUND_NOT_EXIST.getMsg());
        }
        // 校验退款单的类型
        if (shopOrderRefundEntity.getRefundType() != RefundTypeEnum.REFUND_RETURN) {
            return ResponseDTO.fail("当前退款单类型不支持收货");
        }
        // 校验退款单的状态
        if (shopOrderRefundEntity.getRefundStatus() != RefundStatusEnum.USER_SHIPPED) {
            return ResponseDTO.fail("当前退款单状态不支持收货");
        }
        // 更新退款单状态
        shopOrderRefundEntity.setRefundStatus(RefundStatusEnum.MERCHANT_SHIPPED)
                .setUpdateTime(now());
        int update = shopOrderRefundMapper.updateById(shopOrderRefundEntity);
        if (update <= 0) {
            return ResponseDTO.fail("更新退款单状态失败");
        }

        return ResponseDTO.success("收货成功，请等待退款处理");
    }

    /*
     *  用户发货操作（退款退货）
     * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> userRefundDelivery(RefundDeliveryForm refundDeliveryForm) {
        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if (user == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        //  获取退款单
        ShopOrderRefundEntity shopOrderRefundEntity = shopOrderRefundMapper.selectById(refundDeliveryForm.getRefundId());
        if (shopOrderRefundEntity == null) {
            return ResponseDTO.error(REFUND_NOT_EXIST, REFUND_NOT_EXIST.getMsg());
        }

        // 校验退款单的类型
        if (shopOrderRefundEntity.getRefundType() != RefundTypeEnum.REFUND_RETURN) {
            return ResponseDTO.fail("当前退款单类型不支持发货");
        }
        // 校验退款单的状态
        if (shopOrderRefundEntity.getRefundStatus() != RefundStatusEnum.APPROVED) {
            return ResponseDTO.fail("当前退款单状态不支持发货");
        }
        // 更新退款单状态
        shopOrderRefundEntity.setRefundStatus(RefundStatusEnum.USER_SHIPPED)
                .setUpdateTime(now());
        int update = shopOrderRefundMapper.updateById(shopOrderRefundEntity);
        if (update <= 0) {
            return ResponseDTO.fail("更新退款单状态失败");
        }
        return ResponseDTO.success("发货成功，请等待商家收货");
    }

    /*
     *  退款处理（商户端）
     * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> refundHandle(String refundId) {
        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if (user == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        // 获取退款单
        ShopOrderRefundEntity shopOrderRefundEntity = shopOrderRefundMapper.selectById(refundId);
        if (shopOrderRefundEntity == null) {
            return ResponseDTO.error(REFUND_NOT_EXIST, REFUND_NOT_EXIST.getMsg());
        }
        // 获取订单
        ShopOrderEntity shopOrderEntity = shopOrderMapper.selectById(shopOrderRefundEntity.getOrderId());
        if (shopOrderEntity == null) {
            return ResponseDTO.error(ORDER_NOT_EXIST, ORDER_NOT_EXIST.getMsg());
        }
        // 获取订单项
        ShopOrderItemEntity shopOrderItemEntity = shopOrderItemMapper.selectById(shopOrderRefundEntity.getOrderItemId());
        if (shopOrderItemEntity == null) {
            return ResponseDTO.error(ORDER_ITEM_NOT_EXIST, ORDER_ITEM_NOT_EXIST.getMsg());
        }

        // 根据不同的退款状态进行处理
        if (shopOrderRefundEntity.getRefundType() == RefundTypeEnum.ONLY_REFUND) {
            if (shopOrderRefundEntity.getRefundStatus() == RefundStatusEnum.APPROVED) {
                // 回复用户余额
                User buyer = userMapper.selectById(shopOrderEntity.getUserId());
                buyer.setBalance(buyer.getBalance().add(shopOrderRefundEntity.getRefundAmount()));
                int update = userMapper.updateById(buyer);
                if (update <= 0) {
                    return ResponseDTO.fail("回复用户余额失败");
                }
            }
        } else {
            if (shopOrderRefundEntity.getRefundStatus() == RefundStatusEnum.MERCHANT_SHIPPED) {
                // 回复余额 并增加 sku库存
                User buyer = userMapper.selectById(shopOrderEntity.getUserId());
                buyer.setBalance(buyer.getBalance().add(shopOrderRefundEntity.getRefundAmount()));
                int update = userMapper.updateById(buyer);
                if (update <= 0) {
                    return ResponseDTO.fail("回复用户余额失败");
                }

                SkuEntity skuEntity = skuMapper.selectById(shopOrderItemEntity.getSkuId());
                skuEntity.setStock(Math.addExact(skuEntity.getStock(), shopOrderItemEntity.getQuantity()));
                int update1 = skuMapper.updateById(skuEntity);
                if (update1 <= 0) {
                    return ResponseDTO.fail("增加库存数量失败");
                }
            }
        }

        // 更新订单状态
        shopOrderEntity.setPayStatus(PayStatusEnum.REFUNDED)
                .setOrderStatus(ShopOrderStatusEnum.REFUNDED)
                .setUpdateTime(now());
        int update1 = shopOrderMapper.updateById(shopOrderEntity);
        if (update1 <= 0) {
            return ResponseDTO.fail("更新订单状态失败");
        }

        // 更新退款单状态
        shopOrderRefundEntity.setRefundStatus(RefundStatusEnum.REFUND_SUCCESS)
                             .setUpdateTime(now());
        int update2 = shopOrderRefundMapper.updateById(shopOrderRefundEntity);
        if (update2 <= 0) {
            return ResponseDTO.fail("更新退款单状态失败");
        }

        return ResponseDTO.success("退款成功");
    }
}
