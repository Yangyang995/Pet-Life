package com.petlife.life.front.module.user.controller;

import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.life.front.module.user.domain.Form.UserAddressForm;
import com.petlife.life.front.module.user.domain.Form.UserAuthForm;
import com.petlife.life.front.module.user.domain.vo.*;
import com.petlife.life.front.module.user.service.IUserAddressesService;
import com.petlife.life.front.module.user.service.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@Tag(name = "用户管理接口")
public class UserController {

    @Autowired
    private IUserService userService;
    @Autowired
    private IUserAddressesService userAddressesService;

    @PostMapping("/sendCode")
    @Operation(summary = "发送验证码")
    public ResponseDTO<String> sendCode(@RequestParam String email) {
        return userService.sendCode(email);
    }

    @PostMapping("/register")
    @Operation(summary = "用户注册")
    public ResponseDTO<Map<String, Object>> register(@RequestParam String email,
                                                     @RequestParam String password,
                                                     @RequestParam String account,
                                                     @RequestParam String code) {
        return userService.register(email, password, account, code);
    }

    @PostMapping("/login/email")
    @Operation(summary = "用户邮箱登录")
    public ResponseDTO<Map<String, Object>> loginByEmail(@RequestParam String email, @RequestParam String password) {
        return userService.loginByEmail(email, password);
    }

    @PostMapping("/login/account")
    @Operation(summary = "用户账号登录")
    public ResponseDTO<Map<String, Object>> loginByAccount(@RequestParam String account, @RequestParam String password) {
        return userService.loginByAccount(account, password);
    }

    @PostMapping("/logout")
    @Operation(summary = "用户登出")
    public ResponseDTO<String> logout(@RequestHeader("Authorization") String token) {
        if (token != null) {
            if (token.startsWith("Bearer ")) {
                token = token.substring("Bearer ".length()).trim();
            }
        }
        return userService.logout(token);
    }

    @PostMapping("/codeValidate")
    @Operation(summary = "验证码校验")
    public ResponseDTO<String> codeValidate(@RequestParam String email,
                                            @RequestParam String code,
                                            @RequestHeader("Authorization") String token) {
        return userService.codeValidate(email, code, token);
    }

    @PostMapping("/forgetPassword")
    @Operation(summary = "忘记密码")
    public ResponseDTO<String> forgetPassword(@RequestParam String password,
                                              @RequestParam String againPassword,
                                              @RequestHeader("Authorization") String token) {
        return userService.forgetPassword(password, againPassword, token);
    }

    @PostMapping("/changePassword")
    @Operation(summary = "修改密码")
    public ResponseDTO<?> changePassword(@RequestParam String email,
                                         @RequestParam String code,
                                         @RequestParam String newPassword,
                                         @RequestParam String oldPassword,
                                         @RequestHeader("Authorization") String token) {
        ResponseDTO<?> responseDTO = userService.changePassword(email, code, newPassword, oldPassword);
        if (responseDTO.getOk()) {
            String processToken = token.substring("Bearer".length()).replaceAll("\\s+", "");
            return userService.logout(processToken);
        }
        return responseDTO;
    }

    @PreAuthorize("hasRole('admin')")
    @GetMapping("/getUserList")
    @Operation(summary = "获取用户列表")
    public ResponseDTO<PageResult<UserListVO>> getUserList(@RequestParam(defaultValue = "1") Integer pageNum,
                                                            @RequestParam(defaultValue = "10") Integer pageSize) {
        return userService.getUserList(pageNum, pageSize);
    }


    @GetMapping("/getUserInfo/userId")
    @Operation(summary = "根据用户ID获取用户信息")
    public ResponseDTO<Map<String, Object>> getUserInfo(@RequestParam Long userId) {
        return userService.getUserInfo(userId);
    }

    @PostMapping("/updateUserInfo")
    @Operation(summary = "更新用户信息")
    public ResponseDTO<String> updateUserInfo(@RequestParam String userName,
                                         @RequestParam String phone,
                                         @RequestParam Integer gender,
                                         @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date birthday) {
        return userService.updateUserInfo(userName, phone, gender, birthday);
    }

    @PostMapping("/updateUserAvatar")
    @Operation(summary = "更新用户头像")
    public ResponseDTO<String> updateUserAvatar(@RequestParam MultipartFile avatarUrl) {
        return userService.updateUserAvatar(avatarUrl);
    }

    @PostMapping("/addUserAddress")
    @Operation(summary = "添加用户地址")
    public ResponseDTO<String> addUserAddress(@RequestBody UserAddressForm userAddressForm) {
        return userAddressesService.addUserAddress(userAddressForm);

    }

    @GetMapping("/UserAddressDetail")
    @Operation(summary = "获取用户地址详情")
    public ResponseDTO<UserAddressVO> getUserAddressDetail(@RequestParam Long id) {
        return userAddressesService.getUserAddressDetail(id);
    }

    @PostMapping("/updateUserAddress")
    @Operation(summary = "更新用户地址")
    public ResponseDTO<String> updateUserAddress(@RequestParam Long id,
                                                  @RequestBody UserAddressForm userAddressForm) {
        return userAddressesService.updateUserAddress(id, userAddressForm);

    }

    @PostMapping("/setDefaultUserAddress")
    @Operation(summary = "设置默认用户地址")
    public ResponseDTO<String> setDefaultUserAddress(@RequestParam Long id) {
        return userAddressesService.setDefaultUserAddress(id);
    }

    @GetMapping("/getDefaultUserAddress")
    @Operation(summary = "获取默认用户地址")
    public ResponseDTO<UserAddressVO> getDefaultUserAddress() {
        UserVO userVO = UserHolder.getUser();
        return userAddressesService.getDefaultUserAddress(userVO.getId());
    }

    @GetMapping("/getUserAddresses")
    @Operation(summary = "分页获取用户地址")
    public ResponseDTO<PageResult<UserAddressVO>> getUserAddresses(@RequestParam Integer pageNum,
                                                                     @RequestParam Integer pageSize) {
        UserVO userVO = UserHolder.getUser();
        return userAddressesService.getUserAddresses(userVO.getId(), pageNum, pageSize);
    }

    @PostMapping("/deleteUserAddress")
    @Operation(summary = "删除用户地址")
    public ResponseDTO<String> deleteUserAddress(@RequestParam Long id) {
        return userAddressesService.deleteUserAddress(id);
    }

     @PostMapping("/userAuth")
    @Operation(summary = "用户认证")
    public ResponseDTO<String> userAuth(@ModelAttribute UserAuthForm userAuthForm) {
        return userService.userAuth(userAuthForm);
    }

    @GetMapping("/getUserAuth")
    @Operation(summary = "用户获取认证信息")
    public ResponseDTO<UserAuthDetailVO> getUserAuth() {
        UserVO userVO = UserHolder.getUser();
        return userService.getUserAuth(userVO.getId());
    }

    @PostMapping("/updateUserAuth")
    @Operation(summary = "更新用户认证信息")
    public ResponseDTO<String> updateUserAuth(@ModelAttribute UserAuthForm userAuthForm) {
        UserVO userVO = UserHolder.getUser();
        return userService.updateUserAuth(userVO.getId(), userAuthForm);
    }

    @PreAuthorize("hasRole('admin')")
    @GetMapping("/getUnAuthUserList")
    @Operation(summary = "管理员获取未认证用户信息列表")
    public ResponseDTO<PageResult<UserAuthListVO>> getUnAuthUserList(@RequestParam(defaultValue = "1") Integer pageNum,
                                                                      @RequestParam(defaultValue = "10") Integer pageSize) {
        return userService.getUnAuthUserList(pageNum, pageSize);
    }

    @PreAuthorize("hasRole('admin')")
    @GetMapping("/getAuthUserList")
    @Operation(summary = "管理员获取已认证用户信息列表")
    public ResponseDTO<PageResult<UserAuthListVO>> getAuthUserList(@RequestParam(defaultValue = "1") Integer pageNum,
                                                                     @RequestParam(defaultValue = "10") Integer pageSize) {
        return userService.getAuthUserList(pageNum, pageSize);
    }


    @PreAuthorize("hasRole('admin')")
    @GetMapping("/getUserAuthDetail")
    @Operation(summary = "管理员获取用户认证详情")
    public ResponseDTO<UserAuthDetailVO> getUserAuthDetail(@RequestParam Long id) {
        return userService.getUserAuthDetail(id);
    }

    @PostMapping("/topUp")
    @Operation(summary = "用户充值")
    public ResponseDTO<String> topUp(@RequestParam BigDecimal amount) {
        UserVO userVO = UserHolder.getUser();
        return userService.topUp(userVO.getId(), amount);
    }

    @GetMapping("/searchBalance")
    @Operation(summary = "查询用户余额")
    public ResponseDTO<BigDecimal> searchBalance() {
        UserVO userVO = UserHolder.getUser();
        return userService.searchBalance(userVO.getId());
    }



}
