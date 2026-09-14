package com.petlife.life.back.module.shop.controller;

import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.back.module.shop.domain.form.AuditForm;
import com.petlife.life.back.module.shop.domain.form.SkuAuditListForm;
import com.petlife.life.back.module.shop.domain.form.SkuListForm;
import com.petlife.life.back.module.shop.domain.vo.ProductAuditListVO;
import com.petlife.life.back.module.shop.domain.vo.SkuAuditListVO;
import com.petlife.life.back.module.shop.domain.vo.SkuListVO;
import com.petlife.life.back.module.shop.service.ISkuAuditService;
import com.petlife.life.back.module.shop.service.ISkuManageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * SkuBackController
 * </p>
 *  sku后台接口
 * @author han
 * @Date 2025/12/12 10:11
 */
@RestController
@RequestMapping("/api/shop-admin/sku")
@Tag(name = "后台业务-电商模块-Sku模块",description = "Sku模块相关接口")
public class SkuBackController {

    @Resource
    private ISkuAuditService skuAuditService;
    @Resource
    private ISkuManageService skuManageService;

    /*
    * Sku审批管理
    * */
    @Operation(summary = "sku审批列表",description = "管理员查询sku审批列表服务")
    @PostMapping("/page-audit-sku-list")
    public ResponseDTO<PageResult<SkuAuditListVO>> pageAuditSkuList(@RequestBody @Validated SkuAuditListForm skuAuditListForm){
        return skuAuditService.pageAuditSkuList(skuAuditListForm);
    }

    @Operation(summary = "sku审批详情",description = "管理员查询sku审批详情服务")
    @GetMapping("/detail-audit-sku/{auditId}")
    public ResponseDTO<SkuAuditListVO> getDetailAuditSkuById(@PathVariable String auditId){
        return skuAuditService.getDetailAuditSkuById(auditId);
    }

    @Operation(summary = "审批sku添加",description = "管理员审批sku添加服务")
    @PostMapping("/audit/add-sku")
    public ResponseDTO<String> auditAddSku(@RequestBody @Validated AuditForm auditForm){
        return skuAuditService.auditAddSku(auditForm);
    }

    @Operation(summary = "审批sku更新",description = "管理员审批sku更新服务")
    @PostMapping("/audit/update-sku")
    public ResponseDTO<String> auditUpdateSku(@RequestBody @Validated AuditForm auditForm){
        return skuAuditService.auditUpdateSku(auditForm);
    }


    /*
    * Sku管理
    * */
    @Operation(summary = "sku列表",description = "管理员查询sku列表服务")
    @PostMapping("/page-sku-list")
    public ResponseDTO<PageResult<SkuListVO>> pageSkuList(@RequestBody @Validated SkuListForm skuListForm){
        return skuManageService.pageSkuList(skuListForm);
    }

    @Operation(summary = "sku详情",description = "管理员查询sku详情服务")
    @GetMapping("/detail-sku/{skuId}")
    public ResponseDTO<SkuListVO> getDetailSkuById(@PathVariable Long skuId){
        return skuManageService.getDetailSkuById(skuId);
    }

    @Operation(summary = "强制删除sku",description = "管理员强制删除sku服务")
    @PostMapping("/force-delete-sku/{skuId}")
    public ResponseDTO<String> forceDeleteSkuById(@PathVariable Long skuId) {
        return skuManageService.forceDeleteSkuById(skuId);
    }

}
