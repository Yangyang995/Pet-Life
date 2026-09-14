package com.petlife.life.front.module.shop.module_product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.base.common.util.BeanUtil;
import com.petlife.life.back.module.shop.domain.entity.ShopAuditEntity;
import com.petlife.life.back.module.shop.mapper.ShopAuditMapper;
import com.petlife.life.front.module.shop.module_product.domain.entity.ProductEntity;
import com.petlife.life.front.module.shop.module_product.domain.entity.ProductTypeEntity;
import com.petlife.life.front.module.shop.module_product.domain.entity.ShopEntity;
import com.petlife.life.front.module.shop.module_product.domain.entity.SkuEntity;
import com.petlife.life.front.module.shop.module_product.domain.form.ShopAddForm;
import com.petlife.life.front.module.shop.module_product.domain.form.ShopProductQueryForm;
import com.petlife.life.front.module.shop.module_product.domain.form.ShopUpdateForm;
import com.petlife.life.front.module.shop.module_product.domain.vo.ShopProductListVO;
import com.petlife.life.front.module.shop.module_product.domain.vo.ShopProductVO;
import com.petlife.life.front.module.shop.module_product.domain.vo.ShopVO;
import com.petlife.life.front.module.shop.module_product.enums.ProductStatusEnum;
import com.petlife.life.front.module.shop.module_product.enums.ShopStatusEnum;
import com.petlife.life.front.module.shop.module_product.enums.ShopTypeEnum;
import com.petlife.life.front.module.shop.module_product.enums.SkuStatusEnum;
import com.petlife.life.front.module.shop.module_product.mapper.*;
import com.petlife.life.front.module.shop.module_product.service.IShopService;
import com.petlife.life.front.module.user.domain.vo.UserVO;
import com.petlife.life.front.module.user.mapper.UserMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static com.petlife.base.common.code.ShopErrorCode.*;
import static com.petlife.base.common.code.UserErrorCode.*;
import static com.petlife.life.back.module.shop.enums.AuditResultEnum.UNDER_REVIEW;
import static com.petlife.life.back.module.shop.enums.AuditTypeEnum.ADD_AUDIT;
import static com.petlife.life.back.module.shop.enums.AuditTypeEnum.UPDATE_AUDIT;
import static com.petlife.life.front.module.shop.module_product.enums.ShopStatusEnum.*;
import static com.petlife.life.front.module.shop.module_product.enums.ShopTypeEnum.CORPORATE_STORES;
import static java.time.LocalDateTime.now;

/**
 * <p>
 * ShopServiceImpl
 * </p>
 *
 * @author han
 * @since 2025/11/13
 */
@Service
@Slf4j
public class ShopServiceImpl extends ServiceImpl<ShopMapper, ShopEntity> implements IShopService {
    @Resource
    private ShopMapper shopMapper;
    @Resource
    private ShopAuditMapper shopAuditMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private ProductMapper productMapper;
    @Resource
    private SkuMapper skuMapper;
    @Resource
    private ProductTypeMapper productTypeMapper;
    @Resource
    private BrandMapper brandMapper;


    /*
    * 获取商铺详情
    * */
    @Override
    public ResponseDTO<ShopVO> getShopDetail(String shopId) {//校验用户是否登录
        UserVO user = UserHolder.getUser();
        if (user == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        //校验商铺是否存在
        ShopEntity shopEntity = shopMapper.selectById(shopId);
        if (shopEntity == null) {
            return ResponseDTO.error(SHOP_NOT_EXIST_OR_USER_NOT_MATCH,SHOP_NOT_EXIST_OR_USER_NOT_MATCH.getMsg());
        }
        //校验商铺状态
        if(shopEntity.getStatus() != OPEN && shopEntity.getStatus() != CLOSE){
            return ResponseDTO.error(SHOP_STATUS_ERROR,SHOP_STATUS_ERROR.getMsg());
        }
        ShopVO shopVO = new ShopVO();
        BeanUtil.copyProperties(shopEntity, shopVO);
        return ResponseDTO.success(shopVO);
    }


    /*
    * 申请商铺
    * */
    @Override
    @Transactional
    public ResponseDTO<String> addShop(ShopAddForm addForm) {
        //校验用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        //检查用户是否已拥有商铺
        Long userId = user.getId();
        int shopCount = shopMapper.isUserHasShop(userId);
        if(shopCount > 0){
            return ResponseDTO.error(USER_HAS_SHOP,USER_HAS_SHOP.getMsg());
        }
        //校验用户是否已提交过申请
        LambdaQueryWrapper<ShopAuditEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopAuditEntity::getUserId,userId)
                    .eq(ShopAuditEntity::getAuditType,ADD_AUDIT)
                    .eq(ShopAuditEntity::getAuditResult,UNDER_REVIEW);
        ShopAuditEntity shopAuditEntityAno = shopAuditMapper.selectOne(queryWrapper);
        if(shopAuditEntityAno != null){
            return ResponseDTO.error(USER_HAS_SHOP_ADD_APPLY,USER_HAS_SHOP_ADD_APPLY.getMsg());
        }
        //用户申请店铺
        ShopEntity shopEntity = new ShopEntity();
        //处理企业店铺的申请
        if(addForm.getShopType() == CORPORATE_STORES){
            shopEntity.setBusinessLicense(addForm.getBusinessLicense());
        }
        shopEntity.setUserId(userId)
                  .setStatus(NOT_OPEN);
        BeanUtil.copyProperties(addForm,shopEntity);
        int isShopInsert = shopMapper.insert(shopEntity);
        //插入商铺申请记录
        ShopAuditEntity shopAuditEntity = new ShopAuditEntity();
        shopAuditEntity.setShopId(shopEntity.getId())
                       .setAuditType(ADD_AUDIT)
                       .setAuditResult(UNDER_REVIEW);
        BeanUtil.copyProperties(shopEntity,shopAuditEntity);
        int isShopAuditInsert = shopAuditMapper.insert(shopAuditEntity);
        if(isShopInsert == 0 || isShopAuditInsert == 0){
            return ResponseDTO.error(SHOP_APPLY_FAILED,SHOP_APPLY_FAILED.getMsg());
        }
        return ResponseDTO.ok("店铺申请发送成功，请等待管理员审核");
    }

    /*
    * 更新店铺信息
    * */
    @Override
    @Transactional
    public ResponseDTO<String> updateShop(ShopUpdateForm updateForm) {
        //校验用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        //校验商铺是否存在
        ShopEntity shopEntity = shopMapper.selectById(updateForm.getShopId());
        if(shopEntity == null){
            return ResponseDTO.error(SHOP_NOT_EXIST_OR_USER_NOT_MATCH,SHOP_NOT_EXIST_OR_USER_NOT_MATCH.getMsg());
        }
        //处理商铺类型
        ShopTypeEnum shopType = updateForm.getShopType();
        if(shopType == CORPORATE_STORES && (updateForm.getBusinessLicense() == null || updateForm.getBusinessLicense().isEmpty())){
            return ResponseDTO.error(BUSINESS_LICENSE_NOT_EMPTY,BUSINESS_LICENSE_NOT_EMPTY.getMsg());
        }
        //校验是否已有更新信息的审核记录
        LambdaQueryWrapper<ShopAuditEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopAuditEntity::getShopId,updateForm.getShopId())
                    .eq(ShopAuditEntity::getAuditType,UPDATE_AUDIT)
                    .eq(ShopAuditEntity::getAuditResult,UNDER_REVIEW);
        ShopAuditEntity shopAuditEntityAno = shopAuditMapper.selectOne(queryWrapper);
        if(shopAuditEntityAno != null){
            return ResponseDTO.error(USER_HAS_SHOP_UPDATE_APPLY,USER_HAS_SHOP_UPDATE_APPLY.getMsg());
        }
        //向审核表中插入数据(此处的更新操作，并没有使店铺先闭店)
        ShopAuditEntity shopAuditEntity = new ShopAuditEntity();
        shopAuditEntity.setShopId(shopEntity.getId())
                       .setAuditType(UPDATE_AUDIT)
                       .setAuditResult(UNDER_REVIEW)
                       .setUserId(user.getId());
        //如果updateForm中的shopType为null，恢复为当前店铺的shopType
        ShopTypeEnum updateFormShopType = updateForm.getShopType();
        if (updateFormShopType == null || updateFormShopType == ShopTypeEnum.TYPE_EMPTY) {
            updateFormShopType = shopEntity.getShopType();
            updateForm.setShopType(updateFormShopType);
        }
        BeanUtil.copyProperties(updateForm,shopAuditEntity);
        int isInsert = shopAuditMapper.insert(shopAuditEntity);
        if(isInsert == 0){
            return ResponseDTO.error(SHOP_INFO_UPDATE_APPLY_FAILED,SHOP_INFO_UPDATE_APPLY_FAILED.getMsg());
        }
        return ResponseDTO.ok("店铺信息更新申请发送成功，请等待管理员审核");
    }


    /*
    * 注销商铺
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> deleteShop(String shopId) {
        //校验用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        ShopEntity shopEntity = shopMapper.selectById(shopId);
        if(shopEntity == null){
            return ResponseDTO.error(SHOP_NOT_EXIST_OR_USER_NOT_MATCH,SHOP_NOT_EXIST_OR_USER_NOT_MATCH.getMsg());
        }
        //校验商铺状态
        if(shopEntity.getStatus() != CLOSE && shopEntity.getStatus() != FROZE){
             return ResponseDTO.error(SHOP_STATUS_ERROR,"欲注销商铺，需先暂停营业");
        }
        //注销商铺
        int isDeleted = shopMapper.deleteByShopId(Long.valueOf(shopId));
        if(isDeleted == 0){
            return ResponseDTO.error(SHOP_DELETE_FAILED,SHOP_DELETE_FAILED.getMsg());
        }
        return ResponseDTO.ok("商铺注销成功");
    }

    /*
    * 店铺商品列表分页展示  TODO 库存问题处理
    * */
    @Override
    @Transactional
    public ResponseDTO<PageResult<ShopProductListVO>> listShopProduct(ShopProductQueryForm queryForm) {
        //校验用户是否登录
        UserVO user = UserHolder.getUser();
        if (user == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        //获取用户店铺id
        Long shopId = userMapper.getShopId(user.getId());
        if(shopId == null){
            return ResponseDTO.error(SHOP_NOT_EXIST_OR_USER_NOT_MATCH,SHOP_NOT_EXIST_OR_USER_NOT_MATCH.getMsg());
        }
        //构建查询条件
        LambdaQueryWrapper<ProductEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ProductEntity::getShopId, shopId)
                    .eq(ProductEntity::getIsDeleted, 0); //只查询未删除的商品

        //添加查询条件
        if (StringUtils.isNotBlank(queryForm.getTitle())) {
            queryWrapper.like(ProductEntity::getTitle, queryForm.getTitle());
        }
        if (StringUtils.isNotBlank(queryForm.getSubTitle())) {
            queryWrapper.like(ProductEntity::getSubTitle, queryForm.getSubTitle());
        }
        if (StringUtils.isNotBlank(queryForm.getProductSn())) {
            queryWrapper.eq(ProductEntity::getProductSn, queryForm.getProductSn());
        }
        if (queryForm.getStatus() != null) {
            queryWrapper.eq(ProductEntity::getStatus, queryForm.getStatus());
        }

        //添加排序条件
        if (queryForm.getSortType() != null) {
            switch (queryForm.getSortType()) {
                case 1: //价格升序
                    queryWrapper.orderByAsc(ProductEntity::getCurrentPrice);
                    break;
                case 2: //价格降序
                    queryWrapper.orderByDesc(ProductEntity::getCurrentPrice);
                    break;
                case 3: //销量升序
                    queryWrapper.orderByAsc(ProductEntity::getSales);
                    break;
                case 4: //销量降序
                    queryWrapper.orderByDesc(ProductEntity::getSales);
                    break;
                default:
                    queryWrapper.orderByDesc(ProductEntity::getUpdateTime); //默认按更新时间降序
                    break;
            }
        } else {
            queryWrapper.orderByDesc(ProductEntity::getUpdateTime);
        }
        //执行分页查询
        Page<ProductEntity> page = new Page<>(queryForm.getPageNum(), queryForm.getPageSize());
        Page<ProductEntity> productPage = productMapper.selectPage(page, queryWrapper);

        if (CollectionUtils.isEmpty(productPage.getRecords())) {
            return ResponseDTO.ok(new PageResult<>());
        }

        //转换VO并处理库存信息
        List<ShopProductListVO> voList = productPage.getRecords().stream()
                .map(product -> {
                    ShopProductListVO vo = new ShopProductListVO();
                    BeanUtil.copyProperties(product, vo);

                    vo.setId(String.valueOf(product.getId()));

                    //设置商品名称（使用title字段）
                    vo.setProductName(product.getTitle());

                    //设置商品类别层级名称
                    vo.setProductType(getProductTypeHierarchyName(product.getTypeId()));

                    //计算商品总库存（所有SKU库存之和）
                    Long totalStock = calculateProductTotalStock(product.getId());
                    vo.setStock(totalStock);

                    //设置商品品牌名称
                    vo.setBrandName(productMapper.getBrandName(product.getBrandId()));

                    //设置商品主图
                    vo.setProductMainImage(product.getMainImage());

                    //设置商品销量
                    vo.setSales(product.getSales());

                    //设置商品当前售价
                    vo.setPrice(product.getCurrentPrice());

                    //设置库存状态
                    vo.setStockStatus(getStockStatus(totalStock));

                    return vo;
                })
                .collect(Collectors.toList());

        //创建PageResult对象
        PageResult<ShopProductListVO> pageResult = PageResult.of(
                productPage.getCurrent(),
                productPage.getSize(),
                productPage.getTotal(),
                productPage.getPages(),
                voList
        );
        return ResponseDTO.ok(pageResult);
    }

    /*
    * 计算商品总库存（所有SKU库存之和）
    * */
    private Long calculateProductTotalStock(Long productId) {
        LambdaQueryWrapper<SkuEntity> skuWrapper = new LambdaQueryWrapper<>();
        skuWrapper.eq(SkuEntity::getProductId, productId)
                  .eq(SkuEntity::getIsDeleted, 0); //只查询未删除的SKU

        List<SkuEntity> skus = skuMapper.selectList(skuWrapper);

        if (CollectionUtils.isEmpty(skus)) {
            return 0L;
        }
        //计算所有SKU库存之和
        return skus.stream()
                .mapToLong(SkuEntity::getStock)
                .sum();
    }

    /*
    * 获取库存状态
     库存不足(少于stock的0.1)，库存充足，已售罄(0)
    * */
    private String getStockStatus(Long totalStock) {
        if (totalStock == null || totalStock <= 0) {
            return "已售罄";
        }

        //计算库存警戒线(低于库存总量10%的视为库存不足)
        double warningThreshold = totalStock * 0.1;
        long stockWarningLine = (long) Math.ceil(warningThreshold);

        if (totalStock <= stockWarningLine) {
            return "库存不足";
        } else {
            return "库存充足";
        }
    }

    /*
     * 获取商品类别层级名称
     * 若有子类别，返回"父类名称/子类名称"
     * 若无子类，直接返回父类名称
     * */
    private String getProductTypeHierarchyName(Long typeId) {
        //获取类别实体
        ProductTypeEntity typeEntity = productTypeMapper.selectById(typeId);
        if (typeEntity == null) {
            return "暂无类别";
        }
        //若typeId的parentId为0，说明只有一个 父类别
        if(typeEntity.getParentId() == 0L){
            return typeEntity.getName();
        }
        //否则，一定有两种类别 即 父类别/子类别
        else{
            //获取父类别名称
            String parentName = productTypeMapper.selectById(typeEntity.getParentId()).getName();
            return parentName + "/" + typeEntity.getName();
        }
    }


    /*
    * 查看店铺中商品详情
    * */
    @Override
    @Transactional
    public ResponseDTO<ShopProductVO> getShopProductDetail(String productId) {
        //校验用户是否登录
        UserVO user = UserHolder.getUser();
        if (user == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        //获取商品实体
        ProductEntity product = productMapper.selectById(productId);
        if (product == null) {
            return ResponseDTO.error(PRODUCT_NOT_EXIST, PRODUCT_NOT_EXIST.getMsg());
        }
        ShopProductVO productVO = new ShopProductVO();
        //复制商品信息到VO
        BeanUtil.copyProperties(product, productVO);
        Long totalStock = calculateProductTotalStock(product.getId());
        productVO.setId(String.valueOf(product.getId()))
                 .setProductType(getProductTypeHierarchyName(product.getTypeId()))
                 .setBrandName(brandMapper.selectById(product.getBrandId()).getName())
                 .setStock(totalStock)
                 .setStockStatus(getStockStatus(totalStock));

        return ResponseDTO.ok(productVO);
    }

    /*
    * 上架/下架商品(面向商家)
    * */
    @Override
    @Transactional
    public ResponseDTO<String> updateProductStatus(String productId, Integer status) {
        //校验用户登录状态
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }

        //获取用户店铺信息
        Long shopId = userMapper.getShopId(userVO.getId());
        if (shopId == null) {
            return ResponseDTO.error(SHOP_NOT_EXIST, SHOP_NOT_EXIST.getMsg());
        }

        //校验商品是否存在且属于当前店铺
        ProductEntity product = productMapper.selectById(productId);
        if (product == null) {
            return ResponseDTO.error(PRODUCT_NOT_EXIST, PRODUCT_NOT_EXIST.getMsg());
        }
        if (!product.getShopId().equals(shopId)) {
            return ResponseDTO.error(PRODUCT_NOT_BELONG_TO_SHOP, PRODUCT_NOT_BELONG_TO_SHOP.getMsg());
        }

        //校验当前状态是否允许操作
       ProductStatusEnum currentStatus = product.getStatus();
       ProductStatusEnum targetStatus = status == 1 ?
       ProductStatusEnum.SHELVES : ProductStatusEnum.REMOVED_FROM_THE_SHELVES;
       if (isStatusChangeAllowed(currentStatus, targetStatus)) {
                return ResponseDTO.error(PRODUCT_STATUS_CHANGE_NOT_ALLOWED,
                    String.format("无法从%s状态变更为%s状态", currentStatus.getDesc(), targetStatus.getDesc()));
            }
       //校验商品库存是否充足
        if(status == 1 && (product.getStock() == null || product.getStock() <= 0)){
            return ResponseDTO.fail("库存不足，无法上架");
        }

        //执行状态变更(商品和商品SKU)
        boolean success = updateProductAndSkusStatus(product, targetStatus);

        if (success) {
            return ResponseDTO.ok("200","商品" + targetStatus.getDesc() + "成功");
        } else {
            return ResponseDTO.error(PRODUCT_SHELVES_UPDATE_FAILED, "商品上架或下架失败");
        }
    }

    /*
    * 批量上架/下架商品(面向商家)
    * */
    @Override
    @Transactional
    public ResponseDTO<String> updateProductStatusBatch(List<String> productIds,Integer status) {
        if (CollectionUtils.isEmpty(productIds)) {
            return ResponseDTO.error(PARAM_ERROR, "参数不能为空");
        }
        //校验用户登录状态
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        //获取用户店铺信息
        Long shopId = userMapper.getShopId(userVO.getId());
        if (shopId == null) {
            return ResponseDTO.error(SHOP_NOT_EXIST, SHOP_NOT_EXIST.getMsg());
        }
        // 查询所有商品信息并验证权限
        List<ProductEntity> productList = productMapper.selectBatchIds(productIds);
        if (CollectionUtils.isEmpty(productList)) {
            return ResponseDTO.fail("商品不存在");
        }

        List<Long> validProductIds = new ArrayList<>();
        List<String> permissionFailedProducts = new ArrayList<>();
        List<String> statusFailedProducts = new ArrayList<>();
        List<String> stockFailedProducts = new ArrayList<>();

        ProductStatusEnum targetStatus = status == 1 ?
                ProductStatusEnum.SHELVES : ProductStatusEnum.REMOVED_FROM_THE_SHELVES;
        String action = status == 1 ? "上架" : "下架";

        for (ProductEntity product : productList) {
            //校验商品归属
            if (!product.getShopId().equals(shopId)) {
                permissionFailedProducts.add(product.getId() + ": 商品不属于当前店铺");
                continue;
            }
            //校验当前状态是否允许操作
            if (isStatusChangeAllowed(product.getStatus(), targetStatus)) {
                statusFailedProducts.add(product.getId() + ": 无法从" +
                        product.getStatus().getDesc() + "状态变更为" + targetStatus.getDesc() + "状态");
                continue;
            }
            //校验商品库存是否充足（上架时需要检查）
            if (status == 1 && (product.getStock() == null || product.getStock() <= 0)) {
                stockFailedProducts.add(product.getId() + ": 库存不足，无法上架");
                continue;
            }

            validProductIds.add(product.getId());
        }

        //执行SQL批量更新
        if (!validProductIds.isEmpty()) {
            //批量更新商品状态
            LambdaUpdateWrapper<ProductEntity> productUpdateWrapper = new LambdaUpdateWrapper<>();
            productUpdateWrapper.in(ProductEntity::getId, validProductIds)
                                .eq(ProductEntity::getIsDeleted, 0)
                                .set(ProductEntity::getStatus, targetStatus)
                                .set(ProductEntity::getUpdateTime, now());
            //如果是上架操作，设置上架时间
            if (status == 1) {
                productUpdateWrapper.set(ProductEntity::getPublishTime, now());
            }
            int productUpdateCount = productMapper.update(null, productUpdateWrapper);

            //批量更新关联SKU状态
            if (productUpdateCount > 0) {
                SkuStatusEnum skuTargetStatus = status == 1 ?
                        SkuStatusEnum.SHELVES : SkuStatusEnum.REMOVED_FROM_THE_SHELVES;

                LambdaUpdateWrapper<SkuEntity> skuUpdateWrapper = new LambdaUpdateWrapper<>();
                skuUpdateWrapper.in(SkuEntity::getProductId, validProductIds)
                                .eq(SkuEntity::getIsDeleted, 0)
                                .set(SkuEntity::getStatus, skuTargetStatus)
                                .set(SkuEntity::getUpdateTime, now());
                if (status == 1) {
                    skuUpdateWrapper.set(SkuEntity::getPublishTime, now());
                }
                skuMapper.update(null, skuUpdateWrapper);
            }

            //构建详细结果报告
            StringBuilder resultMsg = new StringBuilder();
            resultMsg.append("批量").append(action).append("操作完成。");

            if (productUpdateCount > 0) {
                resultMsg.append("成功").append(action).append(productUpdateCount).append("个商品。");
            }
            if (!permissionFailedProducts.isEmpty()) {
                resultMsg.append("权限失败").append(permissionFailedProducts.size()).append("个：")
                        .append(String.join("; ", permissionFailedProducts)).append("。");
            }
            if (!statusFailedProducts.isEmpty()) {
                resultMsg.append("状态检查失败").append(statusFailedProducts.size()).append("个：")
                        .append(String.join("; ", statusFailedProducts)).append("。");
            }
            if (!stockFailedProducts.isEmpty()) {
                resultMsg.append("库存检查失败").append(stockFailedProducts.size()).append("个：")
                        .append(String.join("; ", stockFailedProducts)).append("。");
            }
            return ResponseDTO.ok(resultMsg.toString());
        } else {
            return ResponseDTO.fail("没有符合条件的商品可进行" + action + "操作");
        }
    }

    /*
* 店铺商品状态校验
* */
private boolean isStatusChangeAllowed(ProductStatusEnum currentStatus, ProductStatusEnum targetStatus) {
    //不允许的操作
    if (currentStatus == ProductStatusEnum.BANNED) {
        return true; //封禁商品无法操作
    }

    if (currentStatus == ProductStatusEnum.UNDER_REVIEW) {
        return true; //审核中商品无法操作
    }

    //允许的操作：上架 <-> 下架
    return (currentStatus != ProductStatusEnum.SHELVES || targetStatus != ProductStatusEnum.REMOVED_FROM_THE_SHELVES) &&
            (currentStatus != ProductStatusEnum.REMOVED_FROM_THE_SHELVES || targetStatus != ProductStatusEnum.SHELVES);
}

/*
* 更新商品和SKU状态
*/
    private boolean updateProductAndSkusStatus(ProductEntity product, ProductStatusEnum targetStatus) {
        //更新商品状态
        product.setStatus(targetStatus)
               .setUpdateTime(now());
        //如果是上架操作，设置上架时间
        if (targetStatus == ProductStatusEnum.SHELVES) {
            product.setPublishTime(now());
        }
        int isProductUpdate = productMapper.updateById(product);
        if (isProductUpdate == 0) {
            return false;
        }
        //更新关联SKU状态
        updateSkuStatusByProduct(product.getId(), targetStatus);

        return true;
    }

/*
* 更新sku状态
* */
    private void updateSkuStatusByProduct(Long productId, ProductStatusEnum productStatus) {
        //根据商品状态设置SKU状态
        SkuStatusEnum skuStatus = productStatus == ProductStatusEnum.SHELVES ?
                SkuStatusEnum.SHELVES : SkuStatusEnum.REMOVED_FROM_THE_SHELVES;
        //更新该商品下所有SKU的状态
        UpdateWrapper<SkuEntity> wrapper = new UpdateWrapper<>();
        wrapper.eq("product_id", productId)
               .set("status", skuStatus.getValue())
               .set("update_time", now());
        skuMapper.update(null, wrapper);
    }

    /*
     * 根据id获取商铺信息
     * */
    @Override
    public ResponseDTO<ShopEntity> detail(String shopId) {
        ShopEntity shop = shopMapper.selectById(shopId);
        if (shop == null) {
            return ResponseDTO.error(SHOP_NOT_EXIST, SHOP_NOT_EXIST.getMsg());
        }
        return ResponseDTO.ok(shop);
    }

    /*
    * 营业/休息(面向商家)
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> openOrCloseShop(String shopId, Integer status) {
        //校验用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        //校验商铺 ID 是否为空
        if (shopId == null || shopId.isEmpty()) {
            return ResponseDTO.error(PARAM_ERROR, "商铺 ID 不能为空");
        }
        //校验商铺是否存在
        ShopEntity shopEntity = shopMapper.selectById(shopId);
        if(shopEntity == null){
            return ResponseDTO.error(SHOP_NOT_EXIST_OR_USER_NOT_MATCH,SHOP_NOT_EXIST_OR_USER_NOT_MATCH.getMsg());
        }
        //校验是否为店铺所有者
        if (!shopEntity.getUserId().equals(user.getId())) {
            return ResponseDTO.error(SHOP_NOT_EXIST_OR_USER_NOT_MATCH, "无权操作该店铺");
        }
        //校验目标状态是否合法
        if (status != OPEN.getValue() && status != CLOSE.getValue()) {
            return ResponseDTO.error(SHOP_STATUS_ERROR, "只能设置营业或休息状态");
        }
        //获取当前状态
        ShopStatusEnum currentStatus = shopEntity.getStatus();
        //如果已经是目标状态，直接返回
        if (currentStatus.getValue() == status) {
            String action = status == OPEN.getValue() ? "营业" : "休息";
            return ResponseDTO.success("店铺已在" + action + "状态，无需重复操作");
        }
        int isUpdated;
        //根据目标状态执行不同逻辑
        if (status == OPEN.getValue()) {
            // 开店营业
            isUpdated = shopMapper.openOrCloseByShopId(Long.valueOf(shopId),OPEN.getValue());
            if(isUpdated == 0){
                return ResponseDTO.error(SHOP_OPEN_FAILED,SHOP_OPEN_FAILED.getMsg());
            }
        } else {
            // 打烊休息
            isUpdated = shopMapper.openOrCloseByShopId(Long.valueOf(shopId),CLOSE.getValue());
            if(isUpdated == 0){
                return ResponseDTO.error(SHOP_CLOSE_FAILED,SHOP_CLOSE_FAILED.getMsg());
            }
        }
        return ResponseDTO.ok("商铺操作成功");
    }

}
