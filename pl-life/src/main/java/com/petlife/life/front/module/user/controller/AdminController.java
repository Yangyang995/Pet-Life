package com.petlife.life.front.module.user.controller;

import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.user.domain.Form.FosterCouponForm;
import com.petlife.life.front.module.user.domain.vo.UserListVO;
import com.petlife.life.front.module.user.service.IAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user/admin")
@Tag(name = "审核接口")
public class AdminController {

    @Autowired
    @Qualifier("adminServiceImpl")
    private IAdminService adminService;

    @PreAuthorize("hasRole('admin')")
    @PostMapping("/review/auth")
    @Operation(summary = "审核用户认证")
    public ResponseDTO<String> reviewAuth(@RequestParam Long authRecordId,
                                          @RequestParam String status) {
        return adminService.reviewAuth(authRecordId, status);
    }

    @PreAuthorize("hasRole('admin')")
    @PostMapping("/review/fosterInfo")
    @Operation(summary = "审核寄养方信息")
    public ResponseDTO<String> reviewFosterInfo(@RequestParam Long id,
                                                @RequestParam String status) {
        return adminService.reviewFosterInfo(id, status);
    }

    @PreAuthorize("hasRole('admin')")
    @PostMapping("/grantFosterCoupon")
    @Operation(summary = "发放寄养优惠券")
    public ResponseDTO<Long> grantFosterCoupon(@RequestBody FosterCouponForm fosterCouponForm) {
        return adminService.grantFosterCoupon(fosterCouponForm);
    }

    @PreAuthorize("hasRole('admin')")
    @PostMapping("/banUser")
    @Operation(summary = "封禁用户")
    public ResponseDTO<String> banUser(@RequestParam Long id) {
        return adminService.banUser(id);
    }

    @PreAuthorize("hasRole('admin')")
    @PostMapping("/unbanUser")
    @Operation(summary = "解封用户")
    public ResponseDTO<String> unbanUser(@RequestParam Long id) {
        return adminService.unbanUser(id);
    }

    @GetMapping("/getUser")
    @Operation(summary = "查询用户")
    public ResponseDTO<PageResult<UserListVO>> getUser(@RequestParam(defaultValue = "1") Long pageNum,
                                                       @RequestParam(defaultValue = "10") Long pageSize,
                                                       @RequestParam String keyword) {
        return adminService.getUser(pageNum, pageSize, keyword);
    }
}
