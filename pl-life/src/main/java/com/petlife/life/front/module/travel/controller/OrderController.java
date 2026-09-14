package com.petlife.life.front.module.travel.controller;

import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.base.handler.BusinessException;
import com.petlife.life.front.module.travel.domain.dto.TravelOrderPayForm;
import com.petlife.life.front.module.travel.domain.vo.ProductOrderVO;
import com.petlife.life.front.module.travel.service.ProductOrderIService;
import com.petlife.life.front.module.user.domain.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * 旅游酒店订单
 */
@Slf4j
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/travel/order")
@Tag(name = "旅游订单接口")
public class OrderController {

    private final ProductOrderIService productOrderIService;

    @GetMapping("/{orderNo}")
    @Operation(summary = "订单详情（当前用户）")
    public ResponseDTO<ProductOrderVO> detail(@PathVariable String orderNo) {
        Long userId = requireUserId();
        return ResponseDTO.success(productOrderIService.getDetailForUser(orderNo, userId));
    }

    @GetMapping("/page")
    @Operation(summary = "我的订单分页")
    public ResponseDTO<PageResult<ProductOrderVO>> page(
            @Parameter(description = "页码，从1开始") @RequestParam(defaultValue = "1") long current,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") long size,
            @Parameter(description = "状态：0待支付 1已支付 2已取消 3已完成，不传查全部") @RequestParam(required = false) Integer status) {
        Long userId = requireUserId();
        return ResponseDTO.success(productOrderIService.pageMyOrders(userId, status, current, size));
    }

    @PostMapping("/{orderNo}/cancel")
    @Operation(summary = "取消待支付订单（释放库存）")
    public ResponseDTO<Boolean> cancel(@PathVariable String orderNo, Integer typeId) {
        Long userId = requireUserId();
        productOrderIService.cancelUnpaid(orderNo, userId, typeId);
        return ResponseDTO.success(true);
    }

    @PostMapping("/{orderNo}/pay")
    @Operation(summary = "发起支付（异步：投递 RabbitMQ，由支付消费者幂等更新为已支付）")
    public ResponseDTO<Boolean> pay(@PathVariable String orderNo, @RequestBody(required = false) TravelOrderPayForm form) {
        Long userId = requireUserId();
        BigDecimal actual = form != null ? form.getActualAmount() : null;
        productOrderIService.submitTravelOrderPayment(orderNo, userId, actual);
        return ResponseDTO.success(true);
    }

    @PostMapping("/{orderNo}/complete")
    @Operation(summary = "确认完成（已支付 -> 已完成）")
    public ResponseDTO<Boolean> complete(@PathVariable String orderNo) {
        Long userId = requireUserId();
        productOrderIService.completePaid(orderNo, userId);
        return ResponseDTO.success(true);
    }

    private static Long requireUserId() {
        UserVO user = UserHolder.getUser();
        if (user == null) {
            throw new BusinessException("请先登录");
        }
        return user.getId();
    }
}
