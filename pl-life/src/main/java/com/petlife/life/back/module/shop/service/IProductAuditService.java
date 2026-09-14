package com.petlife.life.back.module.shop.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.back.module.shop.domain.entity.ProductAuditEntity;
import com.petlife.life.back.module.shop.domain.form.AuditForm;
import com.petlife.life.back.module.shop.domain.form.ProductAuditListForm;
import com.petlife.life.back.module.shop.domain.vo.ProductAuditListVO;

public interface IProductAuditService extends IService<ProductAuditEntity> {

// 审批商品添加
    ResponseDTO<String> auditAddProduct(AuditForm auditForm);

// 审批商品更新
    ResponseDTO<String> auditUpdateProduct(AuditForm auditForm);

// 分页查询商品审核列表
    ResponseDTO<PageResult<ProductAuditListVO>> getPageProductAuditList(ProductAuditListForm productAuditListForm);

// 查询商品审核详情
    ResponseDTO<ProductAuditListVO> getDetailProductAuditById(String auditId);
}
