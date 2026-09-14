package com.petlife.life.back.module.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.back.module.shop.domain.entity.ShopAuditEntity;
import com.petlife.life.back.module.shop.domain.form.AuditForm;
import com.petlife.life.back.module.shop.domain.form.ShopAuditListForm;
import com.petlife.life.back.module.shop.domain.vo.ShopAuditListVO;

public interface IShopAuditService extends IService<ShopAuditEntity> {

// 审批店铺添加
    ResponseDTO<String> auditAddShop(AuditForm auditForm);

// 审批店铺更新
    ResponseDTO<String> auditUpdateShop(AuditForm auditForm);

// 分页查询店铺审核列表
    ResponseDTO<PageResult<ShopAuditListVO>> getPageShopAuditList(ShopAuditListForm shopAuditListForm);

// 查询店铺审核详情
    ResponseDTO<ShopAuditListVO> getDetailShopAuditById(String auditId);
}
