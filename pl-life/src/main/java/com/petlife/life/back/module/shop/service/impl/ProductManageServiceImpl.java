package com.petlife.life.back.module.shop.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.life.back.module.shop.domain.form.ProductFreezeForm;
import com.petlife.life.back.module.shop.domain.form.ProductListForm;
import com.petlife.life.back.module.shop.domain.form.ShopFreezeForm;
import com.petlife.life.back.module.shop.domain.vo.ProductListVO;
import com.petlife.life.back.module.shop.mapper.ProductManageMapper;
import com.petlife.life.back.module.shop.service.IProductManageService;
import com.petlife.life.back.module.shop.service.IShopManageService;
import com.petlife.life.front.module.shop.module_product.domain.entity.ProductEntity;
import com.petlife.life.front.module.shop.module_product.mapper.ProductMapper;
import com.petlife.life.front.module.shop.module_product.mapper.SkuMapper;
import com.petlife.life.front.module.user.domain.vo.UserVO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.petlife.base.common.code.ShopErrorCode.*;
import static com.petlife.base.common.code.UserErrorCode.LOGIN_STATE_INVALID;
import static com.petlife.base.common.util.PageUtil.convert2PageResult;
import static com.petlife.life.front.module.shop.module_product.enums.ProductStatusEnum.BANNED;

/**
 * <p>
 * ProductManageServiceImpl
 * </p>
 *
 * @author han
 * @Date 2026/3/21 09:32
 */
@Service
@Slf4j
public class ProductManageServiceImpl implements IProductManageService {

    @Resource
    private ProductManageMapper productManageMapper;
    @Resource
    private ProductMapper productMapper;
    @Resource
    private SkuMapper skuMapper;
    @Resource
    private IShopManageService shopManageService;

    /*
    * 分页查询商品列表
    * */
    @Override
    public ResponseDTO<PageResult<ProductListVO>> getPageProductList(ProductListForm productListForm) {
        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        // 分页查询商品列表
        Page<ProductListVO> page = new Page<>(productListForm.getCurrent(),productListForm.getPageSize());
        IPage<ProductListVO> resultPage = productManageMapper.getProductList(page,productListForm);
        if(resultPage == null){
            return ResponseDTO.ok(
                    convert2PageResult(new Page<>(productListForm.getCurrent(), productListForm.getPageSize()), null));
        }
        PageResult<ProductListVO> pageResult = PageResult.of(
                resultPage.getCurrent(),
                resultPage.getSize(),
                resultPage.getTotal(),
                resultPage.getPages(),
                resultPage.getRecords());

        return ResponseDTO.ok(pageResult);
    }

    /*
    * 查询商品详情
    * */
    @Override
    public ResponseDTO<ProductListVO> getDetailProductById(String id) {
        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        // 查询商品详情
        ProductEntity productEntity = productMapper.selectById(id);
        String productId = String.valueOf(productEntity.getId());
        String shopId = String.valueOf(productEntity.getShopId());

        ProductListVO productListVO = new ProductListVO();
        BeanUtils.copyProperties(productEntity,productListVO);
        productListVO.setId(productId);
        productListVO.setShopId(shopId);

        return ResponseDTO.ok(productListVO);
    }

    /*
    * 封禁商品
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> banProduct(ProductFreezeForm productFreezeForm) {
        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }

        try {
            // 校验商品是否存在
            ProductEntity productEntity = productMapper.selectById(productFreezeForm.getProductId());
            if(productEntity == null){
                return ResponseDTO.error(PRODUCT_NOT_EXIST,PRODUCT_NOT_EXIST.getMsg());
            }

            // 检查商品当前状态
            if(productEntity.getStatus() == BANNED){
                return ResponseDTO.fail("商品已被封禁，无需重复操作");
            }

            // 封禁商品
            int result = productManageMapper.banProduct(Long.valueOf(productFreezeForm.getProductId()));
            if(result <= 0){
                return ResponseDTO.error(PRODUCT_BAN_FAILED,PRODUCT_BAN_FAILED.getMsg());
            }
            log.info("管理员{}封禁商品{}，商品标题：{}", user.getId(), productFreezeForm.getProductId(), productEntity.getTitle());

            // 只有当设置了冻结时间类型时才封禁商铺
            if (productFreezeForm.getFreezeTimeType() != null && productFreezeForm.getFreezeTimeType().getValue() >= 0) {
                // 获取商品所属商铺ID
                Long shopId = productEntity.getShopId();

                // 创建商铺冻结请求
                ShopFreezeForm shopFreezeForm = new ShopFreezeForm();
                shopFreezeForm.setShopId(shopId.toString());
                shopFreezeForm.setFreezeReason(productFreezeForm.getFreezeReason());
                shopFreezeForm.setFreezeTimeType(productFreezeForm.getFreezeTimeType());
                if (productFreezeForm.getFreezeTimeType() == ShopFreezeForm.FreezeTimeType.CUSTOM && productFreezeForm.getCustomFreezeDays() != null) {
                    shopFreezeForm.setCustomFreezeDays(productFreezeForm.getCustomFreezeDays());
                }

                // 调用商铺管理服务冻结商铺
                ResponseDTO<String> freezeResult = shopManageService.freezeShop(shopFreezeForm);
                if (!freezeResult.getData().equals("success")) {
                    log.warn("尝试冻结商铺失败: {}", freezeResult.getMsg());
                    // 即使冻结商铺失败，商品封禁仍然成功
                } else {
                    return ResponseDTO.ok("商品封禁成功，商铺已根据违规程度冻结");
                }
            }
            return ResponseDTO.ok("商品封禁成功");

        } catch (Exception e) {
            log.error("封禁商品失败，商品ID：{}", productFreezeForm.getProductId(), e);
            return ResponseDTO.fail("系统异常，封禁商品失败");
        }

    }

    /*
    *  解封商品
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> unbanProduct(String id) {
        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }

        try {
            // 校验商品是否存在
            ProductEntity productEntity = productMapper.selectById(id);
            if(productEntity == null){
                return ResponseDTO.error(PRODUCT_NOT_EXIST,PRODUCT_NOT_EXIST.getMsg());
            }

            // 检查商品当前状态
            if(productEntity.getStatus() != BANNED){
                return ResponseDTO.fail("商品未被封禁，无法解封");
            }

            // 解封商品
            int result = productManageMapper.unbanProduct(Long.valueOf(id));
            if(result <= 0){
                return ResponseDTO.error(PRODUCT_UNBAN_FAILED,PRODUCT_UNBAN_FAILED.getMsg());
            }
            log.info("管理员{}解封商品{}，商品标题：{}", user.getId(), id, productEntity.getTitle());

            return ResponseDTO.ok("商品解封成功");
        } catch (Exception e) {
            log.error("解封商品失败，商品ID：{}", id, e);
            return ResponseDTO.fail("系统异常，解封商品失败");
        }
    }

    /*
    *  强制删除商品
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> deleteProduct(String id) {
        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if (user == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        try {
            Long productId = Long.valueOf(id);

            // 先删除该商品的所有SKU（软删除）
            int skuDeleted = skuMapper.updateBatchByProductIds(List.of(productId));
            log.info("删除了 {} 个SKU记录", skuDeleted);

            // 再删除商品本身（软删除）
            int productDeleted = productMapper.deleteProduct(id);
            if (productDeleted == 0) {
                return ResponseDTO.error(PRODUCT_REMOVE_FAILED, PRODUCT_REMOVE_FAILED.getMsg());
            }
            return ResponseDTO.ok("商品删除成功");

        } catch (Exception e) {
            log.error("删除商品失败，商品ID：{}", id, e);
            return ResponseDTO.fail("系统异常，删除商品失败");
        }
    }

}
