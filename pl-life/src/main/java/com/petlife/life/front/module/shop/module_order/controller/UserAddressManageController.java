package com.petlife.life.front.module.shop.module_order.controller;

import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.shop.module_order.domain.form.UserAddressAddForm;
import com.petlife.life.front.module.shop.module_order.domain.form.UserAddressListForm;
import com.petlife.life.front.module.shop.module_order.domain.form.UserAddressUpdateForm;
import com.petlife.life.front.module.shop.module_order.domain.vo.UserAddressListVO;
import com.petlife.life.front.module.shop.module_order.service.IUserAddressManageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * UserAddressManageController
 * </p>
 * 用户地址管理控制类
 * @author han
 * @Date 2026/3/26 17:31
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/shop/user-address-manage")
@Tag(name = "前台业务-电商模块-用户收货地址管理模块",description = "用户收货地址管理模块相关接口")
public class UserAddressManageController {


            private final IUserAddressManageService userAddressManageService;


          @Operation(summary = "用户新增地址",description = "新增用户地址")
          @PostMapping("/add")
          public ResponseDTO<String> addUserAddress(@RequestBody UserAddressAddForm userAddressAddForm){
              return userAddressManageService.addUserAddress(userAddressAddForm);
          }


          @Operation(summary = "用户删除地址",description = "删除用户地址")
          @PostMapping("/delete/{addressId}")
          public ResponseDTO<String> deleteUserAddress(@PathVariable String addressId){
              return userAddressManageService.deleteUserAddress(addressId);
          }


          @Operation(summary = "用户修改地址",description = "修改用户地址")
          @PostMapping("/update")
          public ResponseDTO<String> updateUserAddress(@RequestBody UserAddressUpdateForm userAddressUpdateForm){
              return userAddressManageService.updateUserAddress(userAddressUpdateForm);
          }


          @Operation(summary = "根据地址获取地址详情",description = "根据地址ID获取地址详情")
          @GetMapping("/get-address-detail/{addressId}")
          public ResponseDTO<UserAddressListVO> getAddressDetail(@PathVariable String addressId){
              return userAddressManageService.getAddressDetail(addressId);
          }


          @Operation(summary = "用户分页查询地址",description = "分页查询用户地址")
          @PostMapping("/page-query")
          public ResponseDTO<PageResult<UserAddressListVO>> getPageUserAddressList(@RequestBody UserAddressListForm userAddressListForm){
              return userAddressManageService.getPageUserAddressList(userAddressListForm);
          }


          @Operation(summary = "用户获取默认地址",description = "获取用户默认地址(结算页常用)")
          @PostMapping("/get-default-address")
          public ResponseDTO<UserAddressListVO> getDefaultAddress(){
              return userAddressManageService.getDefaultAddress();
          }


          @Operation(summary = "用户设置默认地址",description = "设置用户默认地址")
          @PostMapping("/set-default-address/{addressId}")
          public ResponseDTO<String> setDefaultAddress(@PathVariable String addressId){
              return userAddressManageService.setDefaultAddress(addressId);
          }



}
