package com.petlife.life.front.module.travel.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.petlife.base.common.domain.PageResult;
import com.petlife.life.front.module.travel.domain.dto.ProductOrderDTO;
import com.petlife.life.front.module.travel.domain.entity.ProductOrderEntity;
import com.petlife.life.front.module.travel.domain.vo.ProductOrderVO;

import java.math.BigDecimal;

public interface ProductOrderIService extends IService<ProductOrderEntity> {

    ProductOrderVO saveHotelBookingOrder(ProductOrderDTO dto, Long userId);

    ProductOrderVO getDetailForUser(String orderNo, Long userId);

    PageResult<ProductOrderVO> pageMyOrders(Long userId, Integer status, long current, long size);

    void cancelUnpaid(String orderNo, Long userId, Integer typeId);

    /**
     * 提交支付请求到 MQ（异步）
     */
    void submitTravelOrderPayment(String orderNo, Long userId, BigDecimal actualAmountOrNull);

    /**
     * MQ 消费者调用：幂等将待支付订单置为已支付
     */
    void applyPaymentSuccess(String orderNo, Long userId, BigDecimal actualAmountOrNull);

    void completePaid(String orderNo, Long userId);
}
