package com.petlife.life.back.module.shop.service;


import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.back.module.shop.domain.form.AuditForm;
import com.petlife.life.back.module.shop.domain.form.SkuAuditListForm;
import com.petlife.life.back.module.shop.domain.vo.ProductAuditListVO;
import com.petlife.life.back.module.shop.domain.vo.SkuAuditListVO;

public interface ISkuAuditService {

    //审批sku添加
    ResponseDTO<String> auditAddSku(AuditForm auditForm);

    //审批sku更新
    ResponseDTO<String> auditUpdateSku(AuditForm auditForm);

    //获取审批sku列表
    ResponseDTO<PageResult<SkuAuditListVO>> pageAuditSkuList(SkuAuditListForm skuAuditListForm);

    //获取审批sku详情
    ResponseDTO<SkuAuditListVO> getDetailAuditSkuById(String auditId);
}
