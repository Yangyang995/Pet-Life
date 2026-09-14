package com.petlife.life.back.module.shop.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.life.back.module.shop.domain.entity.ShopAuditEntity;
import com.petlife.life.back.module.shop.domain.form.AuditForm;
import com.petlife.life.back.module.shop.domain.form.ShopAuditListForm;
import com.petlife.life.back.module.shop.domain.vo.ShopAuditListVO;
import com.petlife.life.back.module.shop.mapper.ProductAuditMapper;
import com.petlife.life.back.module.shop.mapper.ShopAuditMapper;
import com.petlife.life.back.module.shop.service.IShopAuditService;
import com.petlife.life.front.module.shop.module_product.domain.entity.ShopEntity;
import com.petlife.life.front.module.shop.module_product.domain.form.ShopUpdateForm;
import com.petlife.life.front.module.shop.module_product.mapper.ShopMapper;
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
import static com.petlife.life.front.module.shop.module_product.enums.ShopStatusEnum.NOT_OPEN;
import static com.petlife.life.front.module.shop.module_product.enums.ShopStatusEnum.OPEN;
import static java.time.LocalDateTime.now;

/**
 * <p>
 * ShopAuditServiceImpl
 * </p>
 *
 * @author han
 * @since 2025/11/26
 */
@Service
@Slf4j
public class ShopAuditServiceImpl extends ServiceImpl<ShopAuditMapper, ShopAuditEntity> implements IShopAuditService {

    @Resource
    private ShopAuditMapper shopAuditMapper;
    @Resource
    private ShopMapper shopMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private ProductAuditMapper productAuditMapper;


    /*
   * 店铺添加审批
   * */
    @Override
    @Transactional
    public ResponseDTO<String> auditAddShop(AuditForm auditForm) {
        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        // 获取审核内容及审核记录
        ShopEntity shopEntity = shopMapper.selectById(auditForm.getAuditContentId());
        if(shopEntity == null){
            return ResponseDTO.error(SHOP_NOT_EXIST,SHOP_NOT_EXIST.getMsg());
        }
        ShopAuditEntity shopAuditEntity = shopAuditMapper.selectById(auditForm.getAuditRecordId());
        if(shopAuditEntity == null){
            return ResponseDTO.error(AUDIT_RECORD_NOT_EXIT,AUDIT_RECORD_NOT_EXIT.getMsg());
        }
        shopAuditEntity.setAuditResult(auditForm.getAuditResult())
                       .setAuditorId(user.getId())
                       .setAuditorName(userMapper.getRealNameById(user.getId()))
                       .setAuditReason(auditForm.getAuditReason())
                       .setAuditTime(now());
        shopAuditMapper.updateById(shopAuditEntity);
        // 更新店铺状态
        if(auditForm.getAuditResult() == AUDIT_PASS){
            shopEntity.setStatus(OPEN)
                      .setOpenTime(now());
        shopMapper.updateById(shopEntity);
            // TODO 信息服务
        }
        else{
            shopEntity.setStatus(NOT_OPEN);   // 不通过，店铺未开业
        shopMapper.updateById(shopEntity);
            // TODO 信息服务
        }
        return ResponseDTO.ok("审批操作成功");
    }

    /*
    * 店铺更新审批
    * */
    @Override
    @Transactional
    public ResponseDTO<String> auditUpdateShop(AuditForm auditForm) {
        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        // 获取审核内容及审核记录
        ShopEntity shopEntity = shopMapper.selectById(auditForm.getAuditContentId());
        if(shopEntity == null){
            return ResponseDTO.error(SHOP_NOT_EXIST,SHOP_NOT_EXIST.getMsg());
        }
        ShopAuditEntity shopAuditEntity = shopAuditMapper.selectById(auditForm.getAuditRecordId());
        if(shopAuditEntity == null){
            return ResponseDTO.error(AUDIT_RECORD_NOT_EXIT,AUDIT_RECORD_NOT_EXIT.getMsg());
        }
        shopAuditEntity.setAuditResult(auditForm.getAuditResult())
                       .setAuditorId(user.getId())
                       .setAuditorName(userMapper.getRealNameById(user.getId()))
                       .setAuditReason(auditForm.getAuditReason())
                       .setAuditTime(now());
        shopAuditMapper.updateById(shopAuditEntity);
        // 更新店铺信息
        if(auditForm.getAuditResult() == AUDIT_PASS){
            //更新店铺信息
            ShopUpdateForm updateForm = new ShopUpdateForm();
            BeanUtils.copyProperties(shopAuditEntity,updateForm);
            int isShopUpdate = shopMapper.updateShop(updateForm);
            if(isShopUpdate == 0){
                return ResponseDTO.error(SHOP_INFO_UPDATE_FAILED,SHOP_INFO_UPDATE_FAILED.getMsg());
            }
            // TODO 信息服务

        }
        else{
            // TODO 信息服务

        }
        return ResponseDTO.ok("审批操作成功");
    }

    /*
    * 分页查询店铺审核列表
    * */
    @Override
    public ResponseDTO<PageResult<ShopAuditListVO>> getPageShopAuditList(ShopAuditListForm shopAuditListForm) {
        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        // 分页查询店铺审核列表
        Page<ShopAuditListVO> page = new Page<>(shopAuditListForm.getCurrent(),shopAuditListForm.getPageSize());
        IPage<ShopAuditListVO> resultPage = shopAuditMapper.getShopAuditList(page,shopAuditListForm);
        if(resultPage == null){
            return ResponseDTO.ok(
                    convert2PageResult(new Page<>(shopAuditListForm.getCurrent(), shopAuditListForm.getPageSize()), null));
        }
        PageResult<ShopAuditListVO> pageResult = PageResult.of(
                resultPage.getCurrent(),
                resultPage.getSize(),
                resultPage.getTotal(),
                resultPage.getPages(),
                resultPage.getRecords());

       return ResponseDTO.ok(pageResult);
    }

    /*
    * 获取店铺审核详情
    * */
    @Override
    public ResponseDTO<ShopAuditListVO> getDetailShopAuditById(String auditId) {
        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        // 查询店铺审核详情
        ShopAuditEntity shopAuditEntity = shopAuditMapper.selectById(auditId);
        String id = String.valueOf(shopAuditEntity.getId());
        String shopId = String.valueOf(shopAuditEntity.getShopId());

        ShopAuditListVO shopAuditListVO = new ShopAuditListVO();
        BeanUtils.copyProperties(shopAuditEntity,shopAuditListVO);
        shopAuditListVO.setId(id);
        shopAuditListVO.setShopId(shopId);

        return ResponseDTO.ok(shopAuditListVO);
    }
}
