package com.petlife.life.front.module.shop.module_market.controller;

import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.shop.module_market.domain.form.ShopCouponAddForm;
import com.petlife.life.front.module.shop.module_market.domain.form.ShopCouponForm;
import com.petlife.life.front.module.shop.module_market.domain.form.ShopCouponUpdateForm;
import com.petlife.life.front.module.shop.module_market.domain.form.UserCouponForm;
import com.petlife.life.front.module.shop.module_market.domain.vo.ShopCouponVO;
import com.petlife.life.front.module.shop.module_market.domain.vo.UserCouponVO;
import com.petlife.life.front.module.shop.module_market.service.IShopCouponsService;
import com.petlife.life.front.module.shop.module_product.domain.vo.ProductTypeVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * ShopCouponsContoller
 * </p>
 * 商铺优惠券控制类
 * @author han
 * @Date 2026/4/12 21:21
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/shop/coupons")
@Tag(name = "前台业务-电商模块-优惠券模块",description = "优惠券模块相关接口")
public class ShopCouponsController {

    private final IShopCouponsService shopCouponsService;

    /*
     面向普通用户端(前台)
     */

    @Operation(summary = "用户领取优惠券",description = "用户领取指定优惠券")
    @PostMapping("/user/receive-coupon/{couponId}")
    @PreAuthorize("hasAnyRole('admin','verified_user')")
    public ResponseDTO<String> receiveCoupon(@PathVariable @Parameter(description = "优惠券id", required = true) String couponId){
        return shopCouponsService.receiveCoupon(couponId);
    }


    @Operation(summary = "用户查询可领取优惠券列表",description = "查询当前可领取的平台券或店铺券")
    @GetMapping("/user/available-receive-coupons")
    @PreAuthorize("hasAnyRole('admin','verified_user')")
    public ResponseDTO<List<UserCouponVO>> getAvailableReceiveCouponsByUser() {
        //return shopCouponsService.getAvailableReceiveCouponsByUser();
        return ResponseDTO.success();
    }


    //@Operation(summary = "用户查询商品可用优惠券列表",description = "获取指定商品可使用的优惠券列表")
    //@GetMapping("/user/available-coupons/{productId}")


    @Operation(summary = "用户查询我的优惠券列表",description = "已经使用过的优惠券将不再展示在列表中，在订单记录中可查看")
    @PostMapping("/user/my-coupons")
    @PreAuthorize("hasAnyRole('admin','verified_user')")
    public ResponseDTO<PageResult<UserCouponVO>> getMyCouponsByUser(@RequestBody UserCouponForm userCouponForm){
        return shopCouponsService.getMyCouponsByUser(userCouponForm);
    }


    @Operation(summary = "用户批量删除优惠券",description = "用户删除已领取的优惠券，删除后优惠券将无法再使用,列表中也不会展示")
    @PostMapping("/user/delete-coupons")
    @PreAuthorize("hasAnyRole('admin','verified_user')")
    public ResponseDTO<String> deleteCouponsByUser(@RequestBody List<String> myCouponIdList){
        return shopCouponsService.deleteCouponsByUser(myCouponIdList);
    }

   /* @Operation(summary = "用户查询订单可用优惠券",description = "下单时查询可用于当前订单的优惠券")
    @GetMapping("/user/order-available-coupons")*/



    @Operation(summary = "优惠券详情(依据身份的不同展示不同的信息)",description = "查看优惠券详细信息和使用规则")
    @GetMapping("/coupon-detail/{couponId}")
    //@PreAuthorize("hasAnyRole('admin','verified_user')")
    public ResponseDTO<?> getCouponDetail(@PathVariable @Parameter(description = "优惠券id", required = true) String couponId){
        return shopCouponsService.getCouponDetail(couponId);
    }



    /*
    * 面向店铺端(具有一定权限)
    * */
    @Operation(summary = "创建优惠券(商家端)",description = "商家创建店铺优惠券")
    @PostMapping("/shop/create-coupon")
    @PreAuthorize("hasAnyRole('admin','verified_user')")
    public ResponseDTO<String> createCouponByShop(@RequestBody @Validated ShopCouponAddForm shopCouponAddForm){
        return shopCouponsService.createCouponByShop(shopCouponAddForm);
    }


    @Operation(summary = "获取该店铺的商品类型",description = "查看当前店铺适用的商品类型列表")
    @GetMapping("/shop/product-types")
    @PreAuthorize("hasAnyRole('admin','verified_user')")
    public ResponseDTO<List<ProductTypeVO>> getProductTypesByShop(){
        return shopCouponsService.getProductTypesByShop();
    }


    @Operation(summary = "更新优惠券(商家端)",description = "修改优惠券信息(数量、时间等)")
    @PostMapping("/shop/update-coupon")
    @PreAuthorize("hasAnyRole('admin','verified_user')")
    public ResponseDTO<String> updateCouponByShop(@RequestBody @Validated ShopCouponUpdateForm shopCouponUpdateForm){
        return shopCouponsService.updateCouponByShop(shopCouponUpdateForm);
    }


    @Operation(summary = "启用/禁用优惠券(商家端)",description = "商家启用或禁用优惠券")
    @PostMapping("/shop/update-coupon-status/{couponId}")
    @PreAuthorize("hasAnyRole('admin','verified_user')")
    public ResponseDTO<String> updateCouponStatus(@PathVariable @Parameter(description = "优惠券id", required = true) String couponId, @RequestParam @Parameter(description = "0-禁用/1-启用", required = true) Integer status){
        return shopCouponsService.updateCouponStatus(couponId,status);
    }


    @Operation(summary = "查询优惠券列表(商家端)",description = "分页查询当前店铺已创建的优惠券")
    @PostMapping("/shop/coupon-list")
    @PreAuthorize("hasAnyRole('admin','verified_user')")
    public ResponseDTO<PageResult<ShopCouponVO>> getCouponListByShop(@RequestBody ShopCouponForm shopCouponForm){
        return shopCouponsService.getCouponListByShop(shopCouponForm);
    }


    @Operation(summary = "商家删除优惠券",description = "删除指定优惠券模板")
    @PostMapping("/shop/delete-coupon/{couponId}")
    @PreAuthorize("hasAnyRole('admin','verified_user')")
    public ResponseDTO<String> deleteCouponByShop(@PathVariable @Parameter(required = true) String couponId){
        return shopCouponsService.deleteCouponByShop(couponId);
    }


    /*@Operation(summary = "优惠券统计信息(商家端)",description = "查看优惠券领取率、使用率等统计数据")
    @GetMapping("/shop/coupon-statistics/{couponId}")*/


}

