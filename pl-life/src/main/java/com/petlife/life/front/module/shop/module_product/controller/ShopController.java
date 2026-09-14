package com.petlife.life.front.module.shop.module_product.controller;

import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.shop.module_product.domain.entity.ShopEntity;
import com.petlife.life.front.module.shop.module_product.domain.form.ShopAddForm;
import com.petlife.life.front.module.shop.module_product.domain.form.ShopProductQueryForm;
import com.petlife.life.front.module.shop.module_product.domain.vo.ShopProductListVO;
import com.petlife.life.front.module.shop.module_product.domain.vo.ShopProductVO;
import com.petlife.life.front.module.shop.module_product.domain.form.ShopUpdateForm;
import com.petlife.life.front.module.shop.module_product.domain.vo.ShopVO;
import com.petlife.life.front.module.shop.module_product.enums.ShopStatusEnum;
import com.petlife.life.front.module.shop.module_product.service.IShopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jdk.jfr.Description;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * ShopController  商铺控制类
 * </p>
 *
 * @author han
 * @since 2025/11/15
 */
@RestController
@RequestMapping("/api/shop/shops")
@Tag(name = "前台业务-电商模块-商铺模块",description = "商铺模块相关接口")
public class ShopController {

   @Resource
   private IShopService shopService;

    @Operation(summary = "查看店铺信息(用户方)",description = "查看店铺信息")
    @GetMapping("/detail/{shopId}")
    public ResponseDTO<ShopVO> getShopDetail(@PathVariable("shopId") String shopId){
        return shopService.getShopDetail(shopId);
    }

    @Operation(summary = "用户申请店铺(面向商家/用户)",description = "一位用户只能申请一个店铺")
    @PostMapping("/add")
    public ResponseDTO<String> addShop(@RequestBody @Validated ShopAddForm addForm){
        return shopService.addShop(addForm);
    }

    @Operation(summary = "更新店铺信息(面向商家)",description = "更新店铺信息")
    @PostMapping("/update")
    @PreAuthorize("hasRole('verified_user') or hasRole('admin')")
    public ResponseDTO<String> updateShop(@RequestBody @Validated ShopUpdateForm updateForm){
        return shopService.updateShop(updateForm);
    }

    @Operation(summary = "注销店铺(面向商家)",description = "删除店铺")
    @PostMapping("/delete/{shopId}")
    @PreAuthorize("hasRole('verified_user') or hasRole('admin')")
    public ResponseDTO<String> deleteShop(@PathVariable("shopId") String shopId){
        return shopService.deleteShop(shopId);
    }

    @Operation(summary = "营业/休息(面向商家)",description = "店铺营业/休息")
    @PostMapping("/open-close/{shopId}")
    @PreAuthorize("hasRole('verified_user') or hasRole('admin')")
    public ResponseDTO<String> openOrCloseShop(@PathVariable("shopId") String shopId, @RequestParam @Schema(description = "1-营业/-2-休息") Integer status){
        return shopService.openOrCloseShop(shopId, status);
    }



    @Operation(summary = "查看该商铺商品列表(面向商家和用户)",description = "查看商铺商品信息(附带sku)")
    @PostMapping("/list")
    @PreAuthorize("hasRole('verified_user') or hasRole('admin')")
    public ResponseDTO<PageResult<ShopProductListVO>> listShopProduct(@RequestBody @Validated ShopProductQueryForm queryForm){
        return shopService.listShopProduct(queryForm);
    }

    @Operation(summary = "查看商品详情(面向商家)",description = "查看商品详情")
    @GetMapping("/list/{productId}")
    @PreAuthorize("hasRole('verified_user') or hasRole('admin')")
    public ResponseDTO<ShopProductVO> getShopProductDetail(@PathVariable("productId") String productId){
        return shopService.getShopProductDetail(productId);
    }

    @Operation(summary = "上架/下架商品(面向商家)",description = "上架/下架商品")
    @PostMapping("/product-status")
    @PreAuthorize("hasRole('verified_user') or hasRole('admin')")
    public ResponseDTO<String> updateProductStatus(@RequestParam String productId, @RequestParam Integer status){
        return shopService.updateProductStatus(productId, status);
    }

    @Operation(summary = "批量上架/下架商品(面向商家)",description = "批量上架/下架商品")
    @PostMapping("/product-status/batch")
    @PreAuthorize("hasRole('verified_user') or hasRole('admin')")
    public ResponseDTO<String> updateProductStatusBatch(@RequestBody @Validated List<String> productIds,Integer status ){
        return shopService.updateProductStatusBatch(productIds,status);
    }

    @Operation(summary = "内部接口：根据id获取商铺的信息")
    @GetMapping("/detail-internal/{shopId}")
    public ResponseDTO<ShopEntity> detail(@PathVariable("shopId") String shopId){
        return shopService.detail(shopId);
    }


    // TODO
    //@Operation(summary = "店铺数据统计(订单数/销售额)")



}
