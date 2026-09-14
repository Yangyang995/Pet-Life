package com.petlife.life.back.module.shop.controller;

import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.back.module.shop.domain.entity.ShopAuditEntity;
import com.petlife.life.back.module.shop.domain.form.AuditForm;
import com.petlife.life.back.module.shop.domain.form.ShopAuditListForm;
import com.petlife.life.back.module.shop.domain.form.ShopFreezeForm;
import com.petlife.life.back.module.shop.domain.form.ShopListForm;
import com.petlife.life.back.module.shop.domain.vo.ShopAuditListVO;
import com.petlife.life.back.module.shop.domain.vo.ShopListVO;
import com.petlife.life.back.module.shop.service.IShopAuditService;
import com.petlife.life.back.module.shop.service.IShopManageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.simpleframework.xml.core.Validate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * ShopBackController
 * </p>
 * 商铺管理后台接口
 * @author han
 * @since 2025/11/26
 */
@RestController
@RequestMapping("/api/shop-admin/shop")
@Tag(name = "后台业务-电商模块-店铺模块",description = "店铺后台模块相关接口")
@PreAuthorize("hasRole('admin')")
public class ShopBackController {

    @Resource
    private IShopAuditService shopAuditService;
    @Resource
    private IShopManageService shopManageService;

    /*
    * 商铺审批管理
    * */
    @Operation(summary = "店铺审批列表",description = "管理员查询店铺审批列表服务")
    @PostMapping("/page-audit-shop-list")
    public ResponseDTO<PageResult<ShopAuditListVO>> getPageShopAuditList(@RequestBody @Validated ShopAuditListForm shopAuditListForm){
        return shopAuditService.getPageShopAuditList(shopAuditListForm);
    }

    @Operation(summary = "审批店铺详情",description = "管理员查询审批店铺详情服务")
    @GetMapping("/detail-audit-shop/{auditId}")
    public ResponseDTO<ShopAuditListVO> getShopAuditById(@PathVariable String auditId){
        return shopAuditService.getDetailShopAuditById(auditId);
    }

    @Operation(summary = "审批店铺添加",description = "管理员审批店铺添加服务")
    @PostMapping("/audit/add-shop")
    public ResponseDTO<String> auditAddShop(@RequestBody @Validated AuditForm auditForm){
        return shopAuditService.auditAddShop(auditForm);
    }

    @Operation(summary = "审批店铺更新",description = "管理员审批店铺更新服务")
    @PostMapping("/audit/update-shop")
    public ResponseDTO<String> auditUpdateShop(@RequestBody @Validated AuditForm auditForm){
        return shopAuditService.auditUpdateShop(auditForm);
    }

    /*
    * 商铺管理
    * */
    @Operation(summary = "分页获取商铺列表",description = "管理员分页获取商铺列表服务")
    @PostMapping("/page-shop-list")
    public ResponseDTO<PageResult<ShopListVO>> getPageShopList(@RequestBody @Validated ShopListForm shopListForm){
        return shopManageService.getPageShopList(shopListForm);
    }

    @Operation(summary = "获取商铺详情",description = "管理员获取商铺详情服务")
    @GetMapping("/detail-shop/{shopId}")
    public ResponseDTO<ShopListVO> getShopById(@PathVariable String shopId){
        return shopManageService.getDetailShopById(shopId);
    }

    @Operation(summary = "冻结商铺",description = "管理员冻结商铺服务")
    @PostMapping("/close-shop")
    public ResponseDTO<String> freezeShop(@RequestBody @Validated ShopFreezeForm shopFreezeForm){
        return shopManageService.freezeShop(shopFreezeForm);
    }

    @Operation(summary = "解冻商铺",description = "管理员解冻商铺服务")
    @PostMapping("/open-shop/{shopId}")
    public ResponseDTO<String> unfreezeShop(@PathVariable String shopId){
        return shopManageService.unfreezeShop(shopId);
    }

    @Operation(summary = "检查商铺是否冻结",description = "管理员检查商铺是否冻结服务")
    @GetMapping("/check-freeze-shop/{shopId}")
    public ResponseDTO<Boolean> checkFreezeShop(@PathVariable String shopId){
        return shopManageService.checkFreezeShop(shopId);
    }

    @Operation(summary = "注销商铺(同时也删除商铺)",description = "管理员强制注销商铺服务")
    @PostMapping("/delete-shop/{shopId}")
    public ResponseDTO<String> cancelShop(@PathVariable String shopId){
        return shopManageService.cancelShop(shopId);
    }


}
