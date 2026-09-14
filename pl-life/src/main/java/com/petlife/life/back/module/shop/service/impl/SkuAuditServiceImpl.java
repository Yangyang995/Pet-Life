package com.petlife.life.back.module.shop.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.base.common.util.BeanUtil;
import com.petlife.life.back.module.shop.domain.entity.SkuAuditEntity;
import com.petlife.life.back.module.shop.domain.form.AuditForm;
import com.petlife.life.back.module.shop.domain.form.SkuAuditListForm;
import com.petlife.life.back.module.shop.domain.vo.SkuAuditListVO;
import com.petlife.life.back.module.shop.mapper.SkuAuditMapper;
import com.petlife.life.back.module.shop.service.ISkuAuditService;
import com.petlife.life.front.module.shop.module_product.domain.entity.SkuEntity;
import com.petlife.life.front.module.shop.module_product.domain.form.SkuUpdateForm;
import com.petlife.life.front.module.shop.module_product.mapper.SkuMapper;
import com.petlife.life.front.module.user.domain.vo.UserVO;
import com.petlife.life.front.module.user.mapper.UserMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.petlife.base.common.code.ShopErrorCode.*;
import static com.petlife.base.common.code.UserErrorCode.*;
import static com.petlife.base.common.util.PageUtil.convert2PageResult;
import static com.petlife.life.back.module.shop.enums.AuditResultEnum.AUDIT_PASS;
import static com.petlife.life.front.module.shop.module_product.enums.SkuStatusEnum.*;
import static java.time.LocalDateTime.now;

/**
 * <p>
 * SkuAuditServiceImpl
 * </p>
 *
 * @author han
 * @Date 2025/12/12 11:06
 */
@Service
@Slf4j
public class SkuAuditServiceImpl extends ServiceImpl<SkuAuditMapper, SkuAuditEntity> implements ISkuAuditService {

    @Resource
    private SkuAuditMapper skuAuditMapper;
    @Resource
    private SkuMapper skuMapper;
    @Resource
    private UserMapper userMapper;

    /*
    * 审批sku添加
    * */
    @Override
    @Transactional
    public ResponseDTO<String> auditAddSku(AuditForm auditForm) {
        //用户登录校验
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        //获取审核内容及审核记录
        SkuEntity skuEntity = skuMapper.selectById(auditForm.getAuditContentId());
        if(skuEntity == null){
            return ResponseDTO.error(SKU_NOT_FOUND,SKU_NOT_FOUND.getMsg());
        }
        SkuAuditEntity skuAuditEntity = skuAuditMapper.selectById(auditForm.getAuditRecordId());
        if(skuAuditEntity == null){
            return ResponseDTO.error(AUDIT_RECORD_NOT_EXIT,AUDIT_RECORD_NOT_EXIT.getMsg());
        }
        skuAuditEntity.setAuditResult(auditForm.getAuditResult())
                      .setAuditorId(user.getId())
                      .setAuditorName(userMapper.getRealNameById(user.getId()))
                      .setAuditReason(auditForm.getAuditReason())
                      .setAuditTime(now());
        skuAuditMapper.updateById(skuAuditEntity);
        //更新SKU状态
        if(auditForm.getAuditResult() == AUDIT_PASS){
            skuEntity.setStatus(SKU_AUDIT_PASS);
            skuMapper.updateById(skuEntity);
            // TODO 信息服务 - 通知商家SKU审核通过
        }
        else{
            skuEntity.setStatus(SKU_AUDIT_FAIL);
            skuMapper.updateById(skuEntity);
            // TODO 信息服务 - 通知商家SKU审核不通过及原因
        }
        return ResponseDTO.ok("SKU添加审批操作成功");
    }

    /*
    * 审批sku更新
    * */
    @Override
    @Transactional
    public ResponseDTO<String> auditUpdateSku(AuditForm auditForm) {
        //用户登录校验
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        //获取审核内容及审核记录
        SkuEntity skuEntity = skuMapper.selectById(auditForm.getAuditContentId());
        if(skuEntity == null){
            return ResponseDTO.error(SKU_NOT_FOUND,SKU_NOT_FOUND.getMsg());
        }
        SkuAuditEntity skuAuditEntity = skuAuditMapper.selectById(auditForm.getAuditRecordId());
        if(skuAuditEntity == null){
            return ResponseDTO.error(AUDIT_RECORD_NOT_EXIT,AUDIT_RECORD_NOT_EXIT.getMsg());
        }
        skuAuditEntity.setAuditResult(auditForm.getAuditResult())
                      .setAuditorId(user.getId())
                      .setAuditorName(userMapper.getRealNameById(user.getId()))
                      .setAuditReason(auditForm.getAuditReason())
                      .setAuditTime(now());
        skuAuditMapper.updateById(skuAuditEntity);
        //更新SKU信息
        if(auditForm.getAuditResult() == AUDIT_PASS){
            if(skuAuditEntity.getSpecJson() != null){
                skuEntity.setSpecJson(skuAuditEntity.getSpecJson())
                         .setSpecText(skuAuditEntity.getSpecText());
            }
            skuEntity.setStatus(SKU_AUDIT_PASS);
            skuMapper.updateById(skuEntity);

            SkuUpdateForm skuUpdateForm = new SkuUpdateForm();
            BeanUtil.copyProperties(skuAuditEntity, skuUpdateForm,"specJson");
            int isUpdate = skuMapper.updateSku(skuUpdateForm,skuEntity.getProductId());
            if(isUpdate == 0){
                return ResponseDTO.error(SKU_UPDATE_FAILED,SKU_UPDATE_FAILED.getMsg());
            }
            // TODO 信息服务 - 通知商家SKU更新审核通过

        }
        else{
            skuEntity.setStatus(SKU_AUDIT_FAIL);
            skuMapper.updateById(skuEntity);
            // TODO 信息服务 - 通知商家SKU更新审核不通过及原因

        }
        return ResponseDTO.ok("SKU更新审批操作成功");
    }

    /*
    * 获取审批sku列表
    * */
    @Override
    @Transactional
    public ResponseDTO<PageResult<SkuAuditListVO>> pageAuditSkuList(SkuAuditListForm skuAuditListForm) {
        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        // 分页查询商品审核列表
        Page<SkuAuditListVO> page = new Page<>(skuAuditListForm.getCurrent(),skuAuditListForm.getPageSize());
        IPage<SkuAuditListVO> resultPage = skuAuditMapper.getSkuAuditList(page,skuAuditListForm);
        if (resultPage == null){
            return ResponseDTO.ok(
                    convert2PageResult(new Page<>(skuAuditListForm.getCurrent(), skuAuditListForm.getPageSize()), null));
        }
        PageResult<SkuAuditListVO> pageResult = PageResult.of(
                resultPage.getCurrent(),
                resultPage.getSize(),
                resultPage.getTotal(),
                resultPage.getPages(),
                resultPage.getRecords()
        );
        return ResponseDTO.ok(pageResult);
    }

    /*
    * 获取审批sku详情
    * */
    @Override
    @Transactional
    public ResponseDTO<SkuAuditListVO> getDetailAuditSkuById(String auditId) {
        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        // 查询sku审核详情
        SkuAuditEntity skuAuditEntity = skuAuditMapper.selectById(auditId);
        String auditRecordId = String.valueOf(skuAuditEntity.getId());
        String skuId = String.valueOf(skuAuditEntity.getSkuId());
        String productId = String.valueOf(skuAuditEntity.getProductId());


        SkuAuditListVO skuAuditListVO = new SkuAuditListVO();
        BeanUtils.copyProperties(skuAuditEntity,skuAuditListVO);
        skuAuditListVO.setId(auditRecordId);
        skuAuditListVO.setSkuId(skuId);
        skuAuditListVO.setProductId(productId);

        return ResponseDTO.ok(skuAuditListVO);
    }
}
