package com.petlife.life.back.module.shop.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.life.back.module.shop.domain.entity.ProductAuditEntity;
import com.petlife.life.back.module.shop.domain.form.AuditForm;
import com.petlife.life.back.module.shop.domain.form.ProductAuditListForm;
import com.petlife.life.back.module.shop.domain.vo.ProductAuditListVO;
import com.petlife.life.back.module.shop.mapper.ProductAuditMapper;
import com.petlife.life.back.module.shop.service.IProductAuditService;
import com.petlife.life.front.module.shop.module_product.domain.entity.ProductEntity;
import com.petlife.life.front.module.shop.module_product.domain.form.ProductUpdateForm;
import com.petlife.life.front.module.shop.module_product.mapper.ProductMapper;
import com.petlife.life.front.module.user.domain.vo.UserVO;
import com.petlife.life.front.module.user.mapper.UserMapper;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.petlife.base.common.code.ShopErrorCode.*;
import static com.petlife.base.common.code.UserErrorCode.*;
import static com.petlife.base.common.util.PageUtil.convert2PageResult;
import static com.petlife.life.back.module.shop.enums.AuditResultEnum.AUDIT_PASS;
import static com.petlife.life.front.module.shop.module_product.enums.ProductStatusEnum.*;
import static java.time.LocalDateTime.now;

/**
 * <p>
 * ProductAuditServiceImpl
 * </p>
 *
 * @author han
 * @since 2025/11/21
 */
@Service
public class ProductAuditServiceImpl extends ServiceImpl<ProductAuditMapper, ProductAuditEntity> implements IProductAuditService {

      @Resource
      private ProductAuditMapper productAuditMapper;
      @Resource
      private ProductMapper productMapper;
      @Resource
      private UserMapper userMapper;


/*
* 审批商品添加
* */
      @Override
      @Transactional
      public ResponseDTO<String> auditAddProduct(AuditForm auditForm) {
         UserVO user = UserHolder.getUser();
         if(user == null){
             return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
         }
         // 获取审核内容及审核记录
         ProductEntity productEntity = productMapper.selectById(auditForm.getAuditContentId());
         if(productEntity == null){
               return ResponseDTO.error(PRODUCT_NOT_EXIST,PRODUCT_NOT_EXIST.getMsg());
         }
         ProductAuditEntity productAuditEntity = productAuditMapper.selectById(auditForm.getAuditRecordId());
         if(productAuditEntity == null){
               return ResponseDTO.error(AUDIT_RECORD_NOT_EXIT,AUDIT_RECORD_NOT_EXIT.getMsg());
         }
         productAuditEntity.setAuditResult(auditForm.getAuditResult())
                           .setAuditorId(user.getId())
                           .setAuditorName(userMapper.getRealNameById(user.getId()))
                           .setAuditReason(auditForm.getAuditReason())
                           .setAuditTime(now());
         productAuditMapper.updateById(productAuditEntity);
         //更新商品状态
      if(auditForm.getAuditResult() == AUDIT_PASS){
               productEntity.setStatus(PRODUCT_AUDIT_PASS);
             int isUpdate = productMapper.updateById(productEntity);
             if(isUpdate == 0){
                  return ResponseDTO.error(PRODUCT_ADD_FAILED,PRODUCT_ADD_FAILED.getMsg());
             }
             // TODO 信息服务

         }
         else{
               productEntity.setStatus(PRODUCT_AUDIT_FAIL);
               productMapper.updateById(productEntity);
               // TODO 信息服务

         }
         return ResponseDTO.ok("审批操作成功");
      }

/*
* 审批商品更新
* */
      @Override
      @Transactional
      public ResponseDTO<String> auditUpdateProduct(AuditForm auditForm) {
            UserVO user = UserHolder.getUser();
            if(user == null){
                  return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
            }
            // 获取审核内容及审核记录
            ProductEntity productEntity = productMapper.selectById(auditForm.getAuditContentId());
            if(productEntity == null){
                  return ResponseDTO.error(PRODUCT_NOT_EXIST,PRODUCT_NOT_EXIST.getMsg());
            }
            ProductAuditEntity productAuditEntity = productAuditMapper.selectById(auditForm.getAuditRecordId());
            if(productAuditEntity == null){
                  return ResponseDTO.error(AUDIT_RECORD_NOT_EXIT,AUDIT_RECORD_NOT_EXIT.getMsg());
            }
      productAuditEntity.setAuditResult(auditForm.getAuditResult())
                        .setAuditorId(user.getId())
                        .setAuditorName(userMapper.getRealNameById(user.getId()))
                        .setAuditReason(auditForm.getAuditReason())
                        .setAuditTime(now());
            productAuditMapper.updateById(productAuditEntity);
            // 更新商品状态
            if(auditForm.getAuditResult() == AUDIT_PASS){
                productEntity.setStatus(PRODUCT_AUDIT_PASS);
                ProductUpdateForm updateForm = new ProductUpdateForm();
                BeanUtils.copyProperties(productAuditEntity,updateForm);
                Long typeId = productEntity.getTypeId();
                if(updateForm.getTypeChild() != null){
                        typeId = updateForm.getTypeChild();
                } else {
                    if(updateForm.getTypeParent() != null){
                        typeId = updateForm.getTypeParent();
                    }
                }
                int isUpdate = productMapper.updateProduct(updateForm, productEntity.getId(), typeId);
                if(isUpdate == 0){
                     return ResponseDTO.error(PRODUCT_UPDATE_FAILED,PRODUCT_UPDATE_FAILED.getMsg());
                }
                // TODO 信息服务

            }
            else{
                  productEntity.setStatus(PRODUCT_AUDIT_FAIL);
                  productMapper.updateById(productEntity);
                  // TODO 信息服务

            }
            return ResponseDTO.ok("审批操作成功");
      }

      /*
      * 分页查询商品审核列表
      * */
    @Override
    public ResponseDTO<PageResult<ProductAuditListVO>> getPageProductAuditList(ProductAuditListForm productAuditListForm) {
        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        // 分页查询商品审核列表
        Page<ProductAuditListVO> page = new Page<>(productAuditListForm.getCurrent(),productAuditListForm.getPageSize());
        IPage<ProductAuditListVO> resultPage = productAuditMapper.getProductAuditList(page,productAuditListForm);
        if (resultPage == null){
            return ResponseDTO.ok(
                    convert2PageResult(new Page<>(productAuditListForm.getCurrent(), productAuditListForm.getPageSize()), null));
       }
       PageResult<ProductAuditListVO> pageResult = PageResult.of(
               resultPage.getCurrent(),
               resultPage.getSize(),
               resultPage.getTotal(),
               resultPage.getPages(),
               resultPage.getRecords()
       );
       return ResponseDTO.ok(pageResult);
    }

    /*
    * 查询商品审核详情
    * */
    @Override
    public ResponseDTO<ProductAuditListVO> getDetailProductAuditById(String auditId) {
        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        // 查询商品审核详情
        ProductAuditEntity productAuditEntity = productAuditMapper.selectById(auditId);
        String id = String.valueOf(productAuditEntity.getId());
        String productId = String.valueOf(productAuditEntity.getProductId());
        String shopId = String.valueOf(productAuditEntity.getShopId());

        ProductAuditListVO productAuditListVO = new ProductAuditListVO();
        BeanUtils.copyProperties(productAuditEntity,productAuditListVO);
        productAuditListVO.setId(id);
        productAuditListVO.setProductId(productId);
        productAuditListVO.setShopId(shopId);

        return ResponseDTO.ok(productAuditListVO);
    }
}
