package com.petlife.life.back.module.shop.controller;


import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.back.module.shop.domain.form.AuditForm;
import com.petlife.life.back.module.shop.domain.form.ProductAuditListForm;
import com.petlife.life.back.module.shop.domain.form.ProductFreezeForm;
import com.petlife.life.back.module.shop.domain.form.ProductListForm;
import com.petlife.life.back.module.shop.domain.vo.ProductAuditListVO;
import com.petlife.life.back.module.shop.domain.vo.ProductListVO;
import com.petlife.life.back.module.shop.service.IProductAuditService;
import com.petlife.life.back.module.shop.service.IProductManageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * ProductBackController </br>
 * 商品管理后台接口
 * </p>
 *
 * @author han
 * @since 2025/11/21
 */
@RestController
@RequestMapping("/api/shop-admin/product")
@Tag(name = "后台业务-电商模块-商品模块",description = "商品后台模块相关接口")
@PreAuthorize("hasRole('admin')")
public class ProductBackController {

    @Resource
    private IProductAuditService productAuditService;
    @Resource
    private IProductManageService productManageService;

    /*
    * 商品审批管理
    * */
    @Operation(summary = "商品审批列表",description = "管理员查询商品审批列表服务")
    @PostMapping("/page-audit-product-list")
    public ResponseDTO<PageResult<ProductAuditListVO>> getPageProductAuditList(@RequestBody @Validated ProductAuditListForm productAuditListForm){
        return productAuditService.getPageProductAuditList(productAuditListForm);
    }

    @Operation(summary = "商品审批详情",description = "管理员查询商品审批详情服务")
    @GetMapping("/detail-audit-product/{auditId}")
    public ResponseDTO<ProductAuditListVO> getProductAuditById(@PathVariable String auditId){
        return productAuditService.getDetailProductAuditById(auditId);
    }

    @Operation(summary = "审批商品添加",description = "管理员审批商品添加服务")
    @PostMapping("/audit/add-product")
    public ResponseDTO<String> auditAddProduct(@RequestBody @Validated AuditForm auditForm){
            return productAuditService.auditAddProduct(auditForm);
    }

    @Operation(summary = "审批商品更新",description = "管理员审批商品更新服务")
    @PostMapping("/audit/update-product")
    public ResponseDTO<String> auditUpdateProduct(@RequestBody @Validated AuditForm auditForm){
            return productAuditService.auditUpdateProduct(auditForm);
    }

    /*
    * 商品管理
    * */
    @Operation(summary = "商品列表",description = "管理员查询商品列表服务")
    @PostMapping("/page-product-list")
    public ResponseDTO<PageResult<ProductListVO>> getPageProductList(@RequestBody @Validated ProductListForm productListForm){
        return productManageService.getPageProductList(productListForm);
    }

    @Operation(summary = "获取商品详情",description = "管理员查询商品详情服务")
    @GetMapping("/detail-product/{productId}")
    public ResponseDTO<ProductListVO> getDetailProductById(@PathVariable("productId") String productId){
        return productManageService.getDetailProductById(productId);
    }

    @Operation(summary = "封禁商品",description = "管理员封禁商品服务(这里商品是永久封禁，同时商铺按严重程度进行封禁)")
    @PostMapping("/ban-product")
    public ResponseDTO<String> banProductById(@RequestBody @Validated ProductFreezeForm productFreezeForm){
        return productManageService.banProduct(productFreezeForm);
    }


    @Operation(summary = "解封商品",description = "管理员解封商品(这里可能是商品误被封禁，需要管理员确认后解封)")
    @PostMapping("/unban-product/{productId}")
    public ResponseDTO<String> unbanProductById(@PathVariable("productId") String productId){
        return productManageService.unbanProduct(productId);
    }

    @Operation(summary = "强制删除商品",description = "管理员强制删除商品服务")
    @PostMapping("/delete-product/{productId}")
    public ResponseDTO<String> deleteProductById(@PathVariable("productId") String productId){
        return productManageService.deleteProduct(productId);
    }

}
