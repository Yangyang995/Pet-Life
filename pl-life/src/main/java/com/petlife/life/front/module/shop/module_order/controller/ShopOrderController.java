package com.petlife.life.front.module.shop.module_order.controller;

import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.shop.module_order.domain.form.*;
import com.petlife.life.front.module.shop.module_order.domain.vo.OrderListVO;
import com.petlife.life.front.module.shop.module_order.domain.vo.RefundApplyVO;
import com.petlife.life.front.module.shop.module_order.domain.vo.ShopOrderVO;
import com.petlife.life.front.module.shop.module_order.service.IShopOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * ShopOrderController
 * </p>
 * 订单控制类
 * @author han
 * @Date 2026/3/26 17:24
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/shop/order")
@Tag(name = "前台业务-电商模块-订单模块",description = "订单模块相关接口")
public class ShopOrderController {

              private final IShopOrderService orderService;

              @Operation(summary = "提交订单(创建订单)", description = "从购物车或直接购买商品创建订单")
              @PostMapping("/create-order")
              public ResponseDTO<String> createOrder(@Valid @RequestBody OrderCreateForm orderCreateForm){
                   return orderService.createOrder(orderCreateForm);
              }

              @Operation(summary = "支付订单-立即购买类型", description = "模拟订单支付")
              @PostMapping("/pay-order-immediate")
              public ResponseDTO<String> payOrderImmediate(@Parameter(description = "订单号", required = true) @RequestParam String orderSn){
                   return orderService.payOrderImmediate(orderSn);
              }


              @Operation(summary = "支付订单-购物车购买类型", description = "模拟订单支付")
              @PostMapping("/pay-order-cart")
              public ResponseDTO<String> payOrderCart(@Parameter(description = "订单号列表", required = true) @RequestBody List<String> orderSnList){
                  return orderService.payOrderCart(orderSnList);
              }


              @Operation(summary = "我的订单列表(用户端)", description = "根据订单状态查询当前用户的订单列表")
              @PostMapping("/my-orders")
              public ResponseDTO<PageResult<OrderListVO>> getOrderList(@RequestBody @Validated OrderListForm orderListForm){
                   return orderService.getOrderList(orderListForm);
              }


              @Operation(summary = "用户取消订单支付-立即购买", description = "用户取消待付款订单")
              @PostMapping("/cancel-immediate")
              public ResponseDTO<String> cancelOrderImmediate(@Parameter(description = "订单号", required = true) @RequestParam String orderSn){
                  return orderService.cancelOrderImmediate(orderSn);
              }

              @Operation(summary = "用户取消订单支付-购物车购买", description = "用户取消待付款订单")
              @PostMapping("/cancel-cart")
              public ResponseDTO<String> cancelOrderCart(@Parameter(description = "订单号列表", required = true) @RequestBody List<String> orderSnList){
                  return orderService.cancelOrderCart(orderSnList);
              }


              @Operation(summary = "订单详情(用户端)", description = "查看订单详细信息")
              @GetMapping("/detail/{orderSn}")
              public ResponseDTO<ShopOrderVO> getOrderDetail(@Parameter(description = "订单号", required = true) @PathVariable String orderSn){
                   return orderService.getOrderDetail(orderSn);
              }


              @Operation(summary = "商家发货(商户端)", description = "商家对订单进行发货操作")
              @PostMapping("/ship-order")
              @PreAuthorize("hasAnyRole('admin','verified_user')")
              public ResponseDTO<String> shipOrder(@RequestBody @Validated OrderShipForm orderShipForm){
                   return orderService.shipOrder(orderShipForm);
              }


              @Operation(summary = "用户确认收货(用户端)", description = "用户确认收到商品")
              @PostMapping("/confirm/{orderSn}")
              public ResponseDTO<String> confirmOrder(@Parameter(description = "订单号", required = true) @PathVariable String orderSn){
                   return orderService.confirmOrder(orderSn);
              }


              @Operation(summary = "商家查看订单列表(商户端)", description = "商家查看自己店铺的所有订单")
              @PostMapping("/shop-order-list")
              @PreAuthorize("hasAnyRole('admin','verified_user')")
              public ResponseDTO<PageResult<ShopOrderVO>> getShopOrderList(@RequestBody @Validated ShopOrderListForm2 ListForm){
                   return orderService.getShopOrderList(ListForm);
              }


              @Operation(summary = "申请退款(用户端)", description = "用户申请退款/退货")
              @PostMapping("/refund-apply")
              public ResponseDTO<String> refundApply(@RequestBody @Validated RefundApplyForm refundApplyForm) {
                  return orderService.refundApply(refundApplyForm);
              }

              @Operation(summary = "处理退款申请(商户端)", description = "处理用户退款申请")
              @PostMapping("/handle-refund")
              @PreAuthorize("hasAnyRole('admin','verified_user')")
              public ResponseDTO<String> handleRefund(@RequestBody @Validated RefundHandleForm refundHandleForm) {
                  return orderService.handleRefund(refundHandleForm);
              }

              @Operation(summary = "查询退款申请列表(商户端)", description = "查询用户退款申请列表")
              @PostMapping("/refund-list")
              @PreAuthorize("hasAnyRole('admin','verified_user')")
              public ResponseDTO<PageResult<RefundApplyVO>> getRefundList(@RequestBody @Validated RefundApplyListForm refundApplyListForm) {
                  return orderService.getRefundList(refundApplyListForm);
              }

              @Operation(summary = "查询退款申请详情(商户端)", description = "查询用户退款申请详情")
              @PostMapping("/refund-detail")
              @PreAuthorize("hasAnyRole('admin','verified_user')")
              public ResponseDTO<RefundApplyVO> getRefundDetail(@RequestParam @Parameter(description = "退款单ID", required = true) String refundId) {
                  return orderService.getRefundDetail(refundId);
              }


              @Operation(summary = "模拟用户发货(适于退款退货)", description = "模拟用户发货操作")
              @PostMapping("/user-refund-delivery")
              public ResponseDTO<String> userRefundDelivery(@RequestBody @Validated RefundDeliveryForm refundDeliveryForm) {
                  return orderService.userRefundDelivery(refundDeliveryForm);
              }


              @Operation(summary = "模拟商户收货(适于退款退货)", description = "模拟用户收货操作")
              @PostMapping("/shop-refund-receive")
              public ResponseDTO<String> shopRefundReceive(@Parameter(description = "退款单ID", required = true) @RequestParam String refundId) {
                  return orderService.shopRefundReceive(refundId);
              }


              @Operation(summary = "模拟退款处理(商户端)", description = "退款处理")
              @PostMapping("/refund-handle")
              @PreAuthorize("hasAnyRole('admin','verified_user')")
              public ResponseDTO<String> refundHandle(@RequestParam @Parameter(description = "退款单ID", required = true) String refundId) {
                  return orderService.refundHandle(refundId);
              }






}
