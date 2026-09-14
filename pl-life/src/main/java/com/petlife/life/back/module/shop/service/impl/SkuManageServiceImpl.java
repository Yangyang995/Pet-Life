package com.petlife.life.back.module.shop.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.life.back.module.shop.domain.form.SkuListForm;
import com.petlife.life.back.module.shop.domain.vo.SkuListVO;
import com.petlife.life.back.module.shop.mapper.SkuManageMapper;
import com.petlife.life.back.module.shop.service.ISkuManageService;
import com.petlife.life.front.module.shop.module_product.domain.entity.SkuEntity;
import com.petlife.life.front.module.shop.module_product.mapper.SkuMapper;
import com.petlife.life.front.module.user.domain.vo.UserVO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.petlife.base.common.code.ShopErrorCode.SKU_DELETE_FAILED;
import static com.petlife.base.common.code.ShopErrorCode.SKU_NOT_FOUND;
import static com.petlife.base.common.code.UserErrorCode.LOGIN_STATE_INVALID;
import static com.petlife.base.common.util.PageUtil.convert2PageResult;

/**
 * <p>
 * SkuManageServiceImpl
 * </p>
 *
 * @author han
 * @Date 2026/3/21 22:06
 */
@Service
@Slf4j
public class SkuManageServiceImpl implements ISkuManageService {
    @Resource
    private SkuManageMapper skuManageMapper;
    @Resource
    private SkuMapper skuMapper;

    /*
    *   分页查询sku列表
    * */
    @Override
    @Transactional
    public ResponseDTO<PageResult<SkuListVO>> pageSkuList(SkuListForm skuListForm) {
        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        // 分页查询商品审核列表
        Page<SkuListVO> page = new Page<>(skuListForm.getCurrent(),skuListForm.getPageSize());
        IPage<SkuListVO> resultPage = skuManageMapper.getSkuList(page,skuListForm);
        if (resultPage == null){
            return ResponseDTO.ok(
                    convert2PageResult(new Page<>(skuListForm.getCurrent(), skuListForm.getPageSize()), null));
        }
        PageResult<SkuListVO> pageResult = PageResult.of(
                resultPage.getCurrent(),
                resultPage.getSize(),
                resultPage.getTotal(),
                resultPage.getPages(),
                resultPage.getRecords()
        );
        return ResponseDTO.ok(pageResult);
    }

    /*
    *   查询sku详情
    * */
    @Override
    public ResponseDTO<SkuListVO> getDetailSkuById(Long skuId) {
        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        // 查询商品审核详情
        SkuEntity skuEntity = skuMapper.selectById(skuId);
        String id = String.valueOf(skuEntity.getSkuId());
        String productId = String.valueOf(skuEntity.getProductId());

        SkuListVO skuListVO = new SkuListVO();
        BeanUtils.copyProperties(skuEntity,skuListVO);
        skuListVO.setSkuId(id);
        skuListVO.setProductId(productId);

        return ResponseDTO.ok(skuListVO);
    }

    /*
    *   强制删除sku（
    * */
    @Override
    public ResponseDTO<String> forceDeleteSkuById(Long skuId) {
        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        //查询sku是否存在
        SkuEntity skuEntity = skuMapper.selectById(skuId);
        if (skuEntity == null){
            return ResponseDTO.error(SKU_NOT_FOUND,SKU_NOT_FOUND.getMsg());
        }

        // 强制删除sku
        int isDeleted = skuMapper.deleteById(skuId);
        if (isDeleted <= 0){
            return ResponseDTO.error(SKU_DELETE_FAILED,SKU_DELETE_FAILED.getMsg());
        }
        return ResponseDTO.ok("删除成功");
    }
}
