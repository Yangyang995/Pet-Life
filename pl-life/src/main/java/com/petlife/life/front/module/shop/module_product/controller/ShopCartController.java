package com.petlife.life.front.module.shop.module_product.controller;

import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.shop.module_product.domain.form.ShopCartAddForm;
import com.petlife.life.front.module.shop.module_product.domain.form.ShopCartSelectForm;
import com.petlife.life.front.module.shop.module_product.domain.form.ShopCartUpdateForm;
import com.petlife.life.front.module.shop.module_product.domain.vo.ShopCartVO;
import com.petlife.life.front.module.shop.module_product.enums.SelectStatusEnum;
import com.petlife.life.front.module.shop.module_product.service.IShopCartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * ShopCartController  购物车控制类
 * </p>
 *
 * @author han
 * @since 2025/11/15
 */
@RestController
@RequestMapping("/api/shop/shop-cart")
@Tag(name = "前台业务-电商模块-购物车模块",description = "购物车模块相关接口")
public class ShopCartController {

      @Resource
      private IShopCartService shopCartService;


    @Operation(summary = "添加商品到购物车(最多可添加99件商品到购物车)")
    @PostMapping("/add")
    public ResponseDTO<String> addToCart(@Validated @RequestBody ShopCartAddForm addForm) {
        return shopCartService.addToCart(addForm);
    }

    @Operation(summary = "获取购物车分页列表")
    @GetMapping("/page-list")
    public ResponseDTO<PageResult<ShopCartVO>> getCartPage(@RequestParam(defaultValue = "1") Integer pageNum,
                                                           @RequestParam(defaultValue = "10") Integer pageSize,
                                                           @Schema(description = "商品选中状态(0-未选中/1-选中)") Integer selectStatus) {
        return shopCartService.getCartProductList(pageNum, pageSize, selectStatus);
    }

    @Operation(summary = "修改购物车中指定商品的数量")
    @PostMapping("/update-quantity")
    public ResponseDTO<String> updateQuantity(@Validated @RequestBody ShopCartUpdateForm updateForm) {
        return shopCartService.updateQuantity(updateForm);
    }

    @Operation(summary = "单个删除：移除购物车单个商品")
    @PostMapping("/remove/{cartId}")
    public ResponseDTO<String> removeFromCart(@PathVariable String cartId) {
        return shopCartService.removeFromCart(cartId);
    }

    @Operation(summary = "批量删除：批量移除购物车商品")
    @PostMapping("/batch-remove")
    public ResponseDTO<String> batchRemoveFromCart(@RequestBody @Validated List<String> cartIds) {
        return shopCartService.batchRemoveFromCart(cartIds);
    }

    @Operation(summary = "清空购物车")
    @PostMapping("/clear")
    public ResponseDTO<String> clearCart() {
        return shopCartService.clearCart();
    }

    @Operation(summary = "获取购物车商品总数量(这里只包含有效条目的数量)")
    @GetMapping("/total-count")
    public ResponseDTO<Integer> getCartCount() {
        return shopCartService.getCartCount();
    }

    @Operation(summary = "获取选中商品的总价(不含优惠券的抵消)")
    @GetMapping("/total-price")
    public ResponseDTO<Double> getSelectedTotalPrice() {
        return shopCartService.getSelectedTotalPrice();
    }


    @Operation(summary = "获取优惠券抵消后选中商品总价")
    @GetMapping("/total-price-coupon")
    public ResponseDTO<Double> getSelectedTotalPriceWithCoupon() {
        return shopCartService.getTotalPriceWithCoupon();
    }

    @Operation(summary = "选中/取消选中商品")
    @PostMapping("/select")
    public ResponseDTO<String> selectItem(@Validated @RequestBody ShopCartSelectForm selectForm) {
        return shopCartService.selectItem(selectForm);
    }

    @Operation(summary = "批量选中")
    @PostMapping("/batch-select")
    public ResponseDTO<String> batchSelect(@RequestBody @Validated List<String> cartIds,@RequestParam Integer selected) {
        return shopCartService.batchSelect(cartIds, selected);
    }

    @Operation(summary = "全选/取消全选")
    @PostMapping("/select-all")
    public ResponseDTO<String> selectAll(@RequestParam Integer selected) {
        return shopCartService.selectAll(selected);
    }


}
