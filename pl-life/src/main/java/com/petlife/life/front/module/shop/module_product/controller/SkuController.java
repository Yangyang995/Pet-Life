package com.petlife.life.front.module.shop.module_product.controller;

import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.shop.module_product.domain.form.SkuAddForm;
import com.petlife.life.front.module.shop.module_product.domain.form.SkuUpdateForm;
import com.petlife.life.front.module.shop.module_product.domain.vo.ShopSkuListVO;
import com.petlife.life.front.module.shop.module_product.domain.vo.ShopSkuVO;
import com.petlife.life.front.module.shop.module_product.service.ISkuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * SkuController  Sku控制类
 * </p>
 *
 * @author han
 * @since 2025/11/15
 */
@RestController
@RequestMapping("/api/shop/sku")
@Tag(name = "前台业务-电商模块-Sku模块",description = "Sku模块相关接口")
public class SkuController {

    @Resource
    private ISkuService skuService;

    @Operation(summary = "添加sku",description = "添加sku服务")
    @PostMapping("/add")
    public ResponseDTO<String> addSku(@RequestBody @Validated List<SkuAddForm> addFormList, @RequestParam String productId){
         return skuService.addSku(addFormList,productId);
    }

    @Operation(summary = "更新sku",description = "更新商品sku信息服务")
    @PostMapping("/update/sku/{productId}")
    public ResponseDTO<String> updateSku(@RequestBody @Validated List<SkuUpdateForm> updateFormList, @PathVariable String productId){
        return skuService.updateSku(updateFormList,productId);
    }

    @Operation(summary = "获取商品sku列表(面向商家)",description = "获取商品sku列表服务")
    @GetMapping("/list")
    public ResponseDTO<PageResult<ShopSkuListVO>> getSkuList(@RequestParam String productId,
                                                             @RequestParam(defaultValue = "1") Integer pageNum,
                                                             @RequestParam(defaultValue = "10") Integer pageSize){
        return skuService.getSkuList(productId,pageNum,pageSize);
    }

    @Operation(summary = "获取sku详情(面向商家)",description = "获取sku详情服务")
    @GetMapping("/detail/{skuId}")
    public ResponseDTO<ShopSkuVO> getSkuDetail(@PathVariable String skuId){
        return skuService.getSkuDetail(skuId);
    }

    @Operation(summary = "删除sku(面向商家)",description = "删除sku服务")
    @PostMapping("/delete/sku/{skuId}")
    public ResponseDTO<String> deleteSku(@PathVariable String skuId){
        return skuService.deleteSku(skuId);
    }

    @Operation(summary = "批量删除sku(面向商家)",description = "批量删除sku")
    @PostMapping("/delete/sku/batch")
    public ResponseDTO<String> deleteSkuBatch(@RequestBody @Validated List<String> skuIds){
        return skuService.deleteSkuBatch(skuIds);
    }

    @Operation(summary = "上架/下架sku(面向商家)",description = "上架/下架sku")
    @PostMapping("/sku-status")
    public ResponseDTO<String> updateSkuStatus(@RequestParam String skuId, @RequestParam Integer status){
        return skuService.updateSkuStatus(skuId,status);
    }

    @Operation(summary = "批量上架/下架sku(面向商家)",description = "批量上架/下架sku")
    @PostMapping("/sku-status/batch")
    public ResponseDTO<String> updateSkuStatusBatch(@RequestBody @Validated List<String> skuIds,Integer status){
        return skuService.updateSkuStatusBatch(skuIds,status);
    }




}
