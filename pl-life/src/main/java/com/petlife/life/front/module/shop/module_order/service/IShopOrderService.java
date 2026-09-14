package com.petlife.life.front.module.shop.module_order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.shop.module_order.domain.entity.ShopOrderEntity;
import com.petlife.life.front.module.shop.module_order.domain.form.*;
import com.petlife.life.front.module.shop.module_order.domain.vo.OrderListVO;
import com.petlife.life.front.module.shop.module_order.domain.vo.RefundApplyVO;
import com.petlife.life.front.module.shop.module_order.domain.vo.ShopOrderVO;
import jakarta.validation.Valid;

import java.util.List;

public interface IShopOrderService extends IService<ShopOrderEntity> {

    // 创建订单
    ResponseDTO<String> createOrder(@Valid OrderCreateForm orderCreateForm);

    // 支付订单(立即购买)
    ResponseDTO<String> payOrderImmediate(String orderSn);

    // 支付订单(购物车)
    ResponseDTO<String> payOrderCart(List<String> orderSnList);

    // 获取订单列表
    ResponseDTO<PageResult<OrderListVO>> getOrderList(OrderListForm orderListForm);

    // 获取订单详情
    ResponseDTO<ShopOrderVO> getOrderDetail(String orderSn);

    // 用户取消订单-立即购买
    ResponseDTO<String> cancelOrderImmediate(String orderSn);

    //  用户取消订单-购物车购买
    ResponseDTO<String> cancelOrderCart(List<String> orderSnList);

    // 商户发货操作
    ResponseDTO<String> shipOrder(OrderShipForm orderShipForm);

    // 确认收货(用户端)
    ResponseDTO<String> confirmOrder(String orderSn);

    // 商户查看订单列表
    ResponseDTO<PageResult<ShopOrderVO>> getShopOrderList(ShopOrderListForm2 listForm);

    // 商户处理退款（同意/拒绝）
    ResponseDTO<String> handleRefund(RefundHandleForm refundHandleForm);

    // 用户申请申请退款
    ResponseDTO<String> refundApply(RefundApplyForm refundApplyForm);

    // 获取退款单列表（商户端）
    ResponseDTO<PageResult<RefundApplyVO>> getRefundList(RefundApplyListForm refundApplyListForm);

    // 获取退款单详情（商户端）
    ResponseDTO<RefundApplyVO> getRefundDetail(String refundId);

    // 商户收货操作（退款退货）
    ResponseDTO<String> shopRefundReceive(String refundId);

    // 用户发货操作
    ResponseDTO<String> userRefundDelivery(RefundDeliveryForm refundDeliveryForm);

    // 退款处理（商户端）
    ResponseDTO<String> refundHandle(String refundId);
}
