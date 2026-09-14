package com.petlife.life.front.module.shop.module_product.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.life.back.module.shop.domain.entity.ProductAuditEntity;
import com.petlife.life.back.module.shop.enums.AuditResultEnum;
import com.petlife.life.back.module.shop.mapper.ProductAuditMapper;
import com.petlife.life.front.module.shop.module_market.domain.vo.ShopCouponVO;
import com.petlife.life.front.module.shop.module_market.domain.vo.UserCouponVO;
import com.petlife.life.front.module.shop.module_market.mapper.ShopCouponsMapper;
import com.petlife.life.front.module.shop.module_product.domain.entity.*;
import com.petlife.life.front.module.shop.module_product.domain.form.*;
import com.petlife.life.front.module.shop.module_product.domain.vo.*;
import com.petlife.life.front.module.shop.module_product.enums.StatusEnum;
import com.petlife.life.front.module.shop.module_product.mapper.*;
import com.petlife.life.front.module.shop.module_product.service.IProductService;
import com.petlife.life.front.module.user.domain.vo.UserVO;
import com.petlife.life.front.module.user.mapper.UserMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

import static com.petlife.base.common.code.ShopErrorCode.*;
import static com.petlife.base.common.code.UserErrorCode.*;
import static com.petlife.base.common.util.PageUtil.convert2PageResult;
import static com.petlife.life.front.module.shop.constant.ProductConstant.TOP_LEVEL;
import static com.petlife.life.back.module.shop.enums.AuditTypeEnum.ADD_AUDIT;
import static com.petlife.life.back.module.shop.enums.AuditTypeEnum.UPDATE_AUDIT;
import static com.petlife.life.front.module.shop.module_product.enums.ProductStatusEnum.REMOVED_FROM_THE_SHELVES;
import static com.petlife.life.front.module.shop.module_product.enums.ProductStatusEnum.UNDER_REVIEW;


/**
 * <p>
 * ProductServiceImpl
 * </p>
 *
 * @author han
 * @since 2025/11/13
 */
@Service
@Slf4j
public class ProductServiceImpl extends ServiceImpl<ProductMapper, ProductEntity> implements IProductService{

    @Resource
    private ProductMapper productMapper;
    @Resource
    private SkuMapper skuMapper;
    @Resource
    private ShopCouponsMapper shopCouponsMapper;
    @Resource
    private ProductTypeMapper productTypeMapper;
    @Resource
    private ShopMapper shopMapper;
    @Resource
    private ProductAuditMapper productAuditMapper;
    @Resource
    private BrandMapper brandMapper;
    @Resource
    private UserMapper userMapper;

    /*@Resource
    private RestHighLevelClient restHighLevelClient;*/

    /*
    * 分页查询获取商品列表   TODO  Elasticsearch分布式搜索引擎
    * */
    @Override
    public ResponseDTO<PageResult<ProductPageVO>> getListProduct(ProductQueryForm queryForm) {
           //校验用户是否登录
           UserVO userVO = UserHolder.getUser();
           if(userVO == null){
               return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
           }
           //查询商品列表
           Page<ProductPageVO> page = new Page<>(queryForm.getCurrent(),queryForm.getPageSize());
           IPage<ProductPageVO> resultPage = productMapper.getListProduct(page,queryForm);
           if(resultPage == null){
               return ResponseDTO.ok(
                       convert2PageResult(new Page<>(queryForm.getCurrent(), queryForm.getPageSize()), null));
           }
           PageResult<ProductPageVO> pageResult = PageResult.of(
                   resultPage.getCurrent(),
                   resultPage.getSize(),
                   resultPage.getTotal(),
                   resultPage.getPages(),
                   resultPage.getRecords());
           return ResponseDTO.ok(pageResult);
    }

    /*
    * 对搜索后的商品进行筛选(EL改进)  TODO
    * */
    @Override
    public ResponseDTO<PageResult<ProductPageVO>> getFilterProduct(ProductFilterForm filterForm) {
        //校验用户是否登录
        UserVO userVO = UserHolder.getUser();
        if(userVO == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        //查询商品列表
        Page<ProductPageVO> page = new Page<>(filterForm.getCurrent(),filterForm.getPageSize());
        IPage<ProductPageVO> resultPage = productMapper.getFilterProduct(page,filterForm);
        if(resultPage == null){
            return ResponseDTO.ok(
                    convert2PageResult(new Page<>(filterForm.getCurrent(), filterForm.getPageSize()), null));
        }
        PageResult<ProductPageVO> pageResult = PageResult.of(
                resultPage.getCurrent(),
                resultPage.getSize(),
                resultPage.getTotal(),
                resultPage.getPages(),
                resultPage.getRecords());
        return ResponseDTO.ok(pageResult);
    }

    /*
    * 获取搜索后商品发货地集合(EL改进)  TODO
    * */
    public ResponseDTO<List<String>> getDelivery(ProductQueryForm queryForm) {
        // 校验用户是否登录
        UserVO userVO = UserHolder.getUser();
        if(userVO == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        List<AddressVO> addressVO = productMapper.getDelivery(queryForm);
        // 收集并去重
        Set<String> addressSet = new TreeSet<>();
        addressVO.stream()
                 .map(AddressVO::getProvince)
                 .filter(Objects::nonNull)
                 .forEach(addressSet::add);
        addressVO.stream()
                 .map(AddressVO::getCity)
                 .filter(Objects::nonNull)
                 .forEach(addressSet::add);
        List<String> delivery = new ArrayList<>(addressSet);
        if(delivery.isEmpty()){
            return ResponseDTO.ok(new ArrayList<>());
        }
        return ResponseDTO.ok(delivery);
    }

    /*
    * 获取搜索后商品的热门品牌集合(EL改进) TODO
    * */
    @Override
    public ResponseDTO<List<String>> getBrand(ProductQueryForm queryForm) {
        // 校验用户是否登录
        UserVO userVO = UserHolder.getUser();
        if(userVO == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        List<String> hotBrands = productMapper.getHotBrands(queryForm);
        return ResponseDTO.ok(hotBrands != null ? hotBrands : new ArrayList<>());
    }

    /*
    * 根据id获取商品详情
    * */
    @Override
    @Transactional
    public ResponseDTO<ProductVO> detailProduct(String productId) {
        // 校验用户是否登录
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        Long userId = userVO.getId();

        // 查询商品详情
        ProductVO productVO = productMapper.detailProduct(productId);

        if (productVO == null) {
            return ResponseDTO.ok(new ProductVO());
        }

        // 获取商品的sku列表
        List<skuVO> skuList = skuMapper.getSkuList(productId);

        //获取商品类型
        Long typeId = productVO.getTypeId();
        // 获取商品所属店铺id
        String shopId = productVO.getShopId();

        //获取商品类型类
        ProductTypeEntity productType = productTypeMapper.selectById(typeId);

        // 获取适用于该商品的优惠券列表
        List<UserCouponVO> couponsList;
        if (productType.getParentId() != 0) {
            // 如果是子类 则需要既查询父类类型优惠券 也要查询子类类型优惠券
            Long childTypeId = productType.getId();
            Long parentTypeId = productType.getParentId();
            couponsList = shopCouponsMapper.getCouponsList(childTypeId,parentTypeId, userId,shopId);
        } else {
            // 如果是父类 则直接查询与父类匹配的优惠券
            couponsList = shopCouponsMapper.getCouponsList(productType.getId(),TOP_LEVEL,userId,shopId);
        }
        // 填充商品详情
        productVO.setSkuList(skuList);
        productVO.setCouponsList(couponsList);
        return ResponseDTO.ok(productVO);
    }

    /*
    * 添加商品服务
    * */
    @Override
    @Transactional
    public ResponseDTO<String> addProduct(ProductAddForm addForm) {
        // 校验用户是否登录
        UserVO userVO = UserHolder.getUser();
        if(userVO == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        // 获取用户的店铺信息
        Long userId = userVO.getId();
        Long shopId;
        QueryWrapper<ShopEntity> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        ShopEntity shopEntity = shopMapper.selectOne(wrapper);
        if(shopEntity == null){
            shopId = 0L;
        } else {
            shopId = shopEntity.getId();
        }
        // 向product表插入数据
        ProductEntity productEntity = new ProductEntity();
        BeanUtil.copyProperties(addForm, productEntity);
        Long typeId;
        Long parentId = addForm.getTypeParent();
        Long childId = addForm.getTypeChild();
        if(childId != null){
            typeId = childId;
        } else {
            typeId = parentId;
        }
        productEntity.setTypeId(typeId)
                     .setShopId(shopId)
                     .setStatus(UNDER_REVIEW);
        int insert = productMapper.insert(productEntity);
        if(insert == 0){
            return ResponseDTO.error(PRODUCT_ADD_FAILED,PRODUCT_ADD_FAILED.getMsg());
        }
        Long productId = productEntity.getId();
        // 向审核表中插入数据(只插入商品信息数据)
        ProductAuditEntity productAuditEntity = new ProductAuditEntity();
        BeanUtil.copyProperties(addForm, productAuditEntity);
        productAuditEntity.setProductId(productId)
                          .setShopId(shopId)
                          .setAuditType(ADD_AUDIT)
                          .setAuditResult(AuditResultEnum.UNDER_REVIEW);
        int inserted = productAuditMapper.insert(productAuditEntity);
        if (inserted == 0) {
            return ResponseDTO.error(PRODUCT_ADD_FAILED,PRODUCT_ADD_FAILED.getMsg());
        }
        return ResponseDTO.ok("商品添加申请发送成功，请等待审核");
    }

    /*
    * 获取品牌列表服务
    * */
    @Override
    public ResponseDTO<Map<Long,String>> getBrandList() {
         // 校验用户是否登录
        UserVO userVO = UserHolder.getUser();
        if(userVO == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        // 获取品牌列表
        QueryWrapper<BrandEntity> wrapper = new QueryWrapper<>();
        wrapper.select("id","name");
        Map<Long,String> brandMap = brandMapper.selectList(wrapper).stream()
                        .collect(Collectors.toMap(BrandEntity::getId, BrandEntity::getName));
        return ResponseDTO.ok(brandMap);
    }

    /*
    * 获取父级类别列表
    * */
    @Override
    public ResponseDTO<Map<Long,String>> getParentTypeList() {
        // 校验用户是否登录
        UserVO userVO = UserHolder.getUser();
        if(userVO == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        QueryWrapper<ProductTypeEntity> wrapper = new QueryWrapper<>();
        wrapper.select("id","name").eq("parent_id",0L);
        Map<Long,String> parentMap = productTypeMapper.selectList(wrapper).stream()
                .collect(Collectors.toMap(ProductTypeEntity::getId, ProductTypeEntity::getName));
        return ResponseDTO.ok(parentMap);
    }

    /*
    * 获取子级类别列表
    * */
    @Override
    public ResponseDTO<Map<Long,String>> getChildTypeList(Long parentId) {
        // 校验用户是否登录
        UserVO userVO = UserHolder.getUser();
        if(userVO == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        QueryWrapper<ProductTypeEntity> wrapper = new QueryWrapper<>();
        wrapper.select("id","name").eq("parent_id",parentId);
        Map<Long,String> childMap = productTypeMapper.selectList(wrapper).stream()
                .collect(Collectors.toMap(ProductTypeEntity::getId, ProductTypeEntity::getName));
        return ResponseDTO.ok(childMap);
    }

    /*
    * 更新商品信息服务
    * */
    @Override
    @Transactional
    public ResponseDTO<String> updateProduct(ProductUpdateForm updateForm,String productId) {
        //校验用户是否登录
        UserVO userVO = UserHolder.getUser();
        if(userVO == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        //获取商品信息
        ProductEntity productEntity = productMapper.selectById(productId);
        if(productEntity == null){
            return ResponseDTO.error(PRODUCT_NOT_EXIST,PRODUCT_NOT_EXIST.getMsg());
        }
        //校验商品状态
        if(productEntity.getStatus() != REMOVED_FROM_THE_SHELVES){
            return ResponseDTO.error(PRODUCT_ERROR_STATUS,"商品需先下架，才可以更新信息");
        }
        //校验是否已有待审核的更新记录
        QueryWrapper<ProductAuditEntity> wrapper = new QueryWrapper<>();
        wrapper.eq("product_id",productId)
               .eq("audit_type",UPDATE_AUDIT)
               .eq("audit_result",AuditResultEnum.UNDER_REVIEW);
        ProductAuditEntity productAuditEntityAno = productAuditMapper.selectOne(wrapper);
        if(productAuditEntityAno != null){
            return ResponseDTO.error(USER_HAS_PRODUCT_UPDATE_APPLY,"已有待审核的更新记录，无法再次提交更新");
        }
        //创建审核记录
        ProductAuditEntity productAuditEntity = new ProductAuditEntity();
        //向审核表中插入数据(只插入商品要更新的信息数据)
        BeanUtil.copyProperties(updateForm, productAuditEntity);
        //处理商品类型
        Long parentId = updateForm.getTypeParent();
        Long childId = updateForm.getTypeChild();
            if(parentId != null){
                if(childId != null){
                    productAuditEntity.setTypeParent(parentId)
                                      .setTypeChild(childId);
                } else {
                    productAuditEntity.setTypeParent(parentId);
                }
            }
        productAuditEntity.setProductId(Long.valueOf(productId))
                          .setShopId(productEntity.getShopId())
                          .setAuditType(UPDATE_AUDIT)
                          .setAuditResult(AuditResultEnum.UNDER_REVIEW);
        int isInsert = productAuditMapper.insert(productAuditEntity);
        if (isInsert == 0) {
            return ResponseDTO.error(PRODUCT_UPDATE_FAILED,PRODUCT_UPDATE_FAILED.getMsg());
        }
        return ResponseDTO.ok("商品更新申请发送成功，请等待审核");
    }

    /*
    * 移除商品服务
    * */
    @Override
    @Transactional
    public ResponseDTO<String> removeProduct(String productId) {
        // 校验用户是否登录
        UserVO userVO = UserHolder.getUser();
        if(userVO == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        //获取用户店铺信息
        Long shopId = userMapper.getShopId(userVO.getId());
        ProductEntity productEntity = productMapper.selectById(productId);
        if(productEntity == null){
            return ResponseDTO.error(PRODUCT_NOT_EXIST,PRODUCT_NOT_EXIST.getMsg());
        }
        //校验商品是否属于该店铺
        if(!Objects.equals(shopId, productEntity.getShopId())){
            return ResponseDTO.error(PRODUCT_NOT_EXIST,PRODUCT_NOT_EXIST.getMsg());
        }
        //校验商品状态
        if(productEntity.getStatus() != REMOVED_FROM_THE_SHELVES){
            return ResponseDTO.error(PRODUCT_ERROR_STATUS,PRODUCT_ERROR_STATUS.getMsg());
        }
        // 删除商品
        productEntity.setIsDeleted(1);
        int isDelete = productMapper.deleteProduct(productId);
        if(isDelete == 0){
            return ResponseDTO.error(PRODUCT_REMOVE_FAILED,PRODUCT_REMOVE_FAILED.getMsg());
        }
        return ResponseDTO.ok("商品移除成功");
    }

    /*
    * 批量移除商品服务
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> removeBatchProduct(List<String> productIds){
        //参数校验
        if (CollectionUtils.isEmpty(productIds)) {
            return ResponseDTO.error(PARAM_ERROR, "产品ID列表不能为空");
        }
        //校验用户登录状态
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        //获取用户店铺信息（只查询一次）
        Long shopId = userMapper.getShopId(userVO.getId());
        if (shopId == null) {
            return ResponseDTO.error(SHOP_NOT_EXIST, SHOP_NOT_EXIST.getMsg());
        }
        //批量查询商品信息
        List<ProductEntity> productList = productMapper.selectBatchIds(productIds);
        if (CollectionUtils.isEmpty(productList)) {
            return ResponseDTO.error(PRODUCT_NOT_EXIST, PRODUCT_NOT_EXIST.getMsg());
        }
        //验证商品归属和状态
        List<Long> validProductIds = new ArrayList<>();
        for (ProductEntity product : productList) {
            if (!Objects.equals(shopId, product.getShopId())) {
               // log.warn("用户{}尝试删除不属于自己店铺的产品{}", userVO.getId(), product.getId());
                continue; //跳过不属于当前店铺的产品
            }
            if (product.getStatus() != REMOVED_FROM_THE_SHELVES) {
               // log.warn("产品{}状态不允许删除，当前状态：{}", product.getId(), product.getStatus());
                continue; //跳过状态不正确的产品
            }
            product.setIsDeleted(1);  //设置删除标记
            validProductIds.add(product.getId());
        }

        //如果没有可删除的商品，返回错误
        if (CollectionUtils.isEmpty(validProductIds)) {
            return ResponseDTO.error(NO_PRODUCTS_TO_REMOVE, NO_PRODUCTS_TO_REMOVE.getMsg());
        }
        //批量更新商品状态
        int updateCount = productMapper.updateBatchByIds(validProductIds);
        //级联删除相关数据
        if (updateCount > 0) {
            // 批量删除商品SKU
            skuMapper.updateBatchByProductIds(validProductIds);
            // 批量删除商品相关评论
        // TODO    productCommentMapper.deleteBatchByProductIds(validProductIds);
            // 其他关联数据删除...
        }
        return ResponseDTO.ok("成功删除" + updateCount + "个商品");
    }

/*
* 根据类别获取商品列表
* */
    public ResponseDTO<PageResult<ProductPageVO>> getProductListByType(Long typeId,Integer pageNum,Integer pageSize){
        //校验用户是否登录
        UserVO userVO = UserHolder.getUser();
        if(userVO == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        //校验类别是否存在
        ProductTypeEntity productType = productTypeMapper.selectById(typeId);
        if(productType == null){
            return ResponseDTO.error(TYPE_NOT_EXIST,TYPE_NOT_EXIST.getMsg());
        }
        //获取父级类别id
        Long parentId = null;
        if(productType.getParentId() != null && productType.getParentId() != 0L){
             parentId = productType.getParentId();
        }
        //查询商品列表
        Page<ProductPageVO> page = new Page<>(pageNum,pageSize);
        IPage<ProductPageVO> resultPage = productMapper.getProductListByType(typeId,parentId,page);
        if(resultPage == null || CollectionUtils.isEmpty(resultPage.getRecords())){
            return ResponseDTO.ok(convert2PageResult(new Page<>(pageNum, pageSize), null));
        }
        PageResult<ProductPageVO> pageResult = PageResult.of(
                resultPage.getCurrent(),
                resultPage.getSize(),
                resultPage.getTotal(),
                resultPage.getPages(),
                resultPage.getRecords());
         return ResponseDTO.ok(pageResult);
   }

   /*
   * 商品类别展示
   * */
    @Override
    public ResponseDTO<List<ProductTypeVO>> getTypeList() {
            //查询所有启用的商品类别
            QueryWrapper<ProductTypeEntity> wrapper = new QueryWrapper<>();
            wrapper.eq("status", StatusEnum.ENABLE.getValue())
                   .eq("is_deleted", 0)
                   .orderByAsc("create_time");

            List<ProductTypeEntity> typeEntities = productTypeMapper.selectList(wrapper);
            if (typeEntities.isEmpty()) {
                return ResponseDTO.ok(new ArrayList<>());
            }

            //构建层级结构
            List<ProductTypeVO> result = buildTypeHierarchy(typeEntities);
            return ResponseDTO.ok(result);
    }

    /*
     * 构建商品类别层级结构
     */
    private List<ProductTypeVO> buildTypeHierarchy(List<ProductTypeEntity> typeEntities) {
        //将实体转换为VO
        List<ProductTypeVO> allTypes = typeEntities.stream()
                .map(this::convertToVO)
                .toList();

        //按父级ID分组
        Map<Long, List<ProductTypeVO>> childrenMap = allTypes.stream()
                .filter(type -> type.getId() != null && !"0".equals(type.getId()))
                .collect(Collectors.groupingBy(type -> {
                    //这里需要获取父级ID，但由于VO中不包含parentId，我们需要从原始实体中获取
                    ProductTypeEntity entity = typeEntities.stream()
                            .filter(e -> String.valueOf(e.getId()).equals(type.getId()))
                            .findFirst()
                            .orElse(null);
                    return entity != null ? entity.getParentId() : 0L;
                }));
        //构建层级结构
        List<ProductTypeVO> result = new ArrayList<>();
        //先添加顶级类别（parentId = 0）
        List<ProductTypeVO> topLevelTypes = allTypes.stream()
                .filter(type -> {
                    ProductTypeEntity entity = typeEntities.stream()
                            .filter(e -> String.valueOf(e.getId()).equals(type.getId()))
                            .findFirst()
                            .orElse(null);
                    return entity != null && entity.getParentId() == 0L;
                })
                .toList();

        for (ProductTypeVO topType : topLevelTypes) {
            //为每个顶级类别设置子类别
            Long topTypeId = Long.valueOf(topType.getId());
            List<ProductTypeVO> children = childrenMap.get(topTypeId);
            if (children != null && !children.isEmpty()) {
                topType.setChildren(children);
            }
            result.add(topType);
        }
        return result;
    }
    /*
     * 将实体转换为VO
     */
    private ProductTypeVO convertToVO(ProductTypeEntity entity) {
        ProductTypeVO vo = new ProductTypeVO();
        vo.setId(String.valueOf(entity.getId()));
        vo.setName(entity.getName());
        return vo;
    }


}
