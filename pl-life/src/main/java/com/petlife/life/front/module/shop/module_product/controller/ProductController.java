package com.petlife.life.front.module.shop.module_product.controller;

import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.shop.module_product.domain.form.*;
import com.petlife.life.front.module.shop.module_product.domain.vo.ProductPageVO;
import com.petlife.life.front.module.shop.module_product.domain.vo.ProductTypeVO;
import com.petlife.life.front.module.shop.module_product.domain.vo.ProductVO;
import com.petlife.life.front.module.shop.module_product.service.IProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * ProductController  商品控制类
 * </p>
 *
 * @author han
 * @since 2025/11/10
 */
@RestController
@RequestMapping("/api/shop/product")
@Tag(name = "前台业务-电商模块-商品模块",description = "商品模块相关接口")
public class ProductController {

    @Resource
    //@Qualifier("productServiceImpl")
    private IProductService productService;

    @Operation(summary = "商品搜索",description = "分页查询获取商品列表")
    @PostMapping("/list")
    public ResponseDTO<PageResult<ProductPageVO>> listProduct(@RequestBody @Validated ProductQueryForm queryForm){
        return productService.getListProduct(queryForm);
    }

    @Operation(summary = "商品搜索+商品筛选",description = "对搜索后的商品进行筛选")
    @PostMapping("/filter")
    public ResponseDTO<PageResult<ProductPageVO>> filterProduct(@RequestBody @Validated ProductFilterForm filterForm){
        return productService.getFilterProduct(filterForm);
    }

    @Operation(summary = "商品类别展示(用于筛选商品)",description = "商品类别展示")
    @GetMapping("/type-list")
    public ResponseDTO<List<ProductTypeVO>> getTypeList(){
        return productService.getTypeList();
    }

    @Operation(summary = "类别筛选商品",description = "根据类别筛选商品")
    @PostMapping("/type")
    public ResponseDTO<PageResult<ProductPageVO>> getProductListByType(@RequestParam Long typeId,
                                                                       @RequestParam(defaultValue = "1") Integer pageNum,
                                                                       @RequestParam(defaultValue = "10") Integer pageSize){
         return productService.getProductListByType(typeId,pageNum,pageSize);
    }

    @Operation(summary = "商品筛选：获取发货地集合",description = "获取搜索后商品发货地集合")
    @PostMapping("/delivery")
    public ResponseDTO<List<String>> getDelivery(@RequestBody @Validated ProductQueryForm queryForm){
        return productService.getDelivery(queryForm);
    }

    @Operation(summary = "商品筛选：获取品牌集合",description = "获取搜索后商品的热门品牌集合")
    @PostMapping("/hot-brands")
    public ResponseDTO<List<String>> getBrand(@RequestBody @Validated ProductQueryForm queryForm){
        return productService.getBrand(queryForm);
    }

    @Operation(summary = "内部接口：根据id获取商品详情",description = "获取商品详情(包括商品详细信息、sku信息、可使用优惠券信息(包含过期的))")
    @GetMapping("/detail/{productId}")
    public ResponseDTO<ProductVO> detailProduct(@PathVariable String productId){
        return productService.detailProduct(productId);
    }

    @Operation(summary = "添加商品",description = "添加商品服务")
    @PostMapping("/add")
    public ResponseDTO<String> addProduct(@RequestBody @Validated ProductAddForm addForm){
        return productService.addProduct(addForm);
    }

    @Operation(summary = "添加商品：品牌列表",description = "添加商品时的品牌列表")
    @GetMapping("/add/brand")
    public ResponseDTO<Map<Long,String>> getBrandList(){
        return productService.getBrandList();
    }

    @Operation(summary = "添加商品：父级类别列表",description = "添加商品时的父级列表")
    @GetMapping("/add/parentType")
    public ResponseDTO<Map<Long,String>> getParentTypeList(){
        return productService.getParentTypeList();
    }

    @Operation(summary = "添加商品：子级类别列表",description = "添加商品时的子级列表")
    @GetMapping("/add/childType")
    public ResponseDTO<Map<Long,String>> getChildTypeList(@RequestParam Long parentId){
        return productService.getChildTypeList(parentId);
    }

    @Operation(summary = "更新商品信息",description = "更新商品信息服务")
    @PostMapping("/update/{productId}")
    public ResponseDTO<String> updateProduct(@RequestBody @Validated ProductUpdateForm updateForm, @PathVariable String productId){
        return productService.updateProduct(updateForm,productId);
    }

    @Operation(summary = "商户移除商品",description = "商户移除商品服务")
    @PostMapping("/remove/{productId}")
    public ResponseDTO<String> removeProduct(@PathVariable String productId){
        return productService.removeProduct(productId);
    }

    @Operation(summary = "用户批量移除商品",description = "用户批量移除商品")
    @PostMapping("/remove/batch")
    public ResponseDTO<String> removeBatchProduct(@RequestBody List<String> productIds){
        return productService.removeBatchProduct(productIds);
    }

    //TODO 收藏商品


}
