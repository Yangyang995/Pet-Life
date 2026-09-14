package com.petlife.life.front.module.user.controller;

import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.life.front.module.user.domain.Form.FosterOrdersForm;
import com.petlife.life.front.module.user.domain.vo.FosterOrderDetailVO;
import com.petlife.life.front.module.user.domain.vo.FosterOrderListVO;
import com.petlife.life.front.module.user.domain.vo.PayFosterOrdersVO;
import com.petlife.life.front.module.user.service.IFosterOrdersService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user/foster-orders")
@Tag(name="寄养订单接口")
public class FosterOrdersController {

    @Autowired
    private IFosterOrdersService fosterOrdersService;

    @PostMapping("/reserveFoster")
    @Operation(summary = "预约寄养订单")
    public ResponseDTO<Map<String, Object>> reserveFoster(@ModelAttribute FosterOrdersForm fosterOrdersForm) {
        return fosterOrdersService.reserveFoster(fosterOrdersForm);
    }

    @PostMapping("/payFosterOrders")
    @Operation(summary = "支付寄养订单")
    public ResponseDTO<String> payFosterOrders(@RequestBody PayFosterOrdersVO payFosterOrdersVO) {
        return fosterOrdersService.payFosterOrders(payFosterOrdersVO);
    }

    @GetMapping("/fosterOrdersDetails")
    @Operation(summary = "获取寄养订单详情")
    public ResponseDTO<FosterOrderDetailVO> getFosterOrdersDetails(@RequestParam Long orderNo) {
        Long userId = UserHolder.getUser().getId();
        return fosterOrdersService.getFosterOrdersDetails(userId,orderNo);
    }

    @GetMapping("/userOrderList")
    @Operation(summary = "分页查看当前用户的所有订单")
    public ResponseDTO<PageResult<FosterOrderListVO>> userOrderList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = UserHolder.getUser().getId();
        return fosterOrdersService.userOrderList(userId, pageNum, pageSize);
    }

    @PreAuthorize("hasRole('verified_user')")
    @GetMapping("/fosterOrdersList")
    @Operation(summary = "分页查看当前寄养方的所有订单")
    public ResponseDTO<PageResult<FosterOrderListVO>> fosterOrdersList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = UserHolder.getUser().getId();
        return fosterOrdersService.fosterOrdersList(userId, pageNum, pageSize);
    }

    @PreAuthorize("hasRole('verified_user')")
    @PostMapping("/finishOrder")
    @Operation(summary = "完成订单")
    public ResponseDTO<String> finishOrder(@RequestParam Long orderNo) {
        Long userId = UserHolder.getUser().getId();
        return fosterOrdersService.finishOrder(userId, orderNo);
    }

    @GetMapping("/applyRefund")
    @Operation(summary = "申请订单退款")
    public ResponseDTO<String> applyRefund(@RequestParam Long orderNo) {
        Long userId = UserHolder.getUser().getId();
        return fosterOrdersService.applyRefund(userId, orderNo);
    }

    @PostMapping("/orderTrend")
    @Operation(summary = "查看寄养人订单趋势")
    public ResponseDTO<Map<String, Object>> orderTrend(@RequestParam Long providerId) {
        return fosterOrdersService.orderTrend(providerId);
    }

}
