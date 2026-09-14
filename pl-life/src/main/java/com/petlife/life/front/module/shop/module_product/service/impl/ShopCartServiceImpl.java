package com.petlife.life.front.module.shop.module_product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.base.common.util.BeanUtil;
import com.petlife.life.front.module.shop.module_market.domain.entity.ShopCouponsEntity;
import com.petlife.life.front.module.shop.module_market.enums.DiscountTypeEnum;
import com.petlife.life.front.module.shop.module_market.mapper.ShopCouponsMapper;
import com.petlife.life.front.module.shop.module_product.domain.entity.*;
import com.petlife.life.front.module.shop.module_product.domain.form.ShopCartAddForm;
import com.petlife.life.front.module.shop.module_product.domain.form.ShopCartSelectForm;
import com.petlife.life.front.module.shop.module_product.domain.form.ShopCartUpdateForm;
import com.petlife.life.front.module.shop.module_product.domain.vo.ShopCartVO;
import com.petlife.life.front.module.shop.module_product.enums.*;
import com.petlife.life.front.module.shop.module_product.mapper.*;
import com.petlife.life.front.module.shop.module_product.service.IShopCartService;
import com.petlife.life.front.module.user.domain.vo.UserVO;
import com.petlife.life.front.module.user.mapper.UserCouponsMapper;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

import static com.petlife.base.common.code.ShopErrorCode.*;
import static com.petlife.base.common.code.UserErrorCode.LOGIN_STATE_INVALID;
import static com.petlife.base.common.code.UserErrorCode.PARAM_ERROR;
import static com.petlife.life.front.module.shop.module_product.enums.CartStatusEnum.INVALID;
import static com.petlife.life.front.module.shop.module_product.enums.CartStatusEnum.VALID;
import static com.petlife.life.front.module.shop.module_market.enums.DiscountTypeEnum.DISCOUNT;
import static com.petlife.life.front.module.shop.module_market.enums.DiscountTypeEnum.FULL_MINUS;
import static com.petlife.life.front.module.shop.module_product.enums.SelectStatusEnum.NOT_SELECT;
import static com.petlife.life.front.module.shop.module_product.enums.SelectStatusEnum.SELECT;
import static com.petlife.life.front.module.shop.module_product.enums.ShopStatusEnum.*;
import static com.petlife.life.front.module.shop.module_product.enums.StatusEnum.ENABLE;
import static java.time.LocalDateTime.now;

/**
 * <p>
 * ShopCartServiceImpl
 * </p>
 *
 * @author han
 * @since 2025/11/13
 */
@Service
@Slf4j
public class ShopCartServiceImpl extends ServiceImpl<ShopCartMapper, ShopCartEntity> implements IShopCartService {

    private static final int MAX_CART_ITEMS = 99;      //购物车的item上限
    private static final int MAX_QUANTITY_PER_ITEM = 99;  //每个item的最大数量上限

    @Resource
    private ShopCartMapper shopCartMapper;
    @Resource
    private ProductMapper productMapper;
    @Resource
    private SkuMapper skuMapper;
    @Resource
    private ShopMapper shopMapper;
    @Resource
    private UserCouponsMapper userCouponsMapper;
    @Resource
    private ShopCouponsMapper shopCouponsMapper;
    @Resource
    private ProductTypeMapper productTypeMapper;


    /*
    * 添加商品到购物车
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> addToCart(ShopCartAddForm addForm) {
        //校验用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        //获取当前购物车的数量(判断是否上限)
        long currentCartCount = this.count(new LambdaQueryWrapper<ShopCartEntity>()
                              .eq(ShopCartEntity::getUserId,user.getId())
                              .eq(ShopCartEntity::getIsDeleted,0));
        //校验商品和sku
        ProductEntity product = productMapper.selectById(addForm.getProductId());
        if(product == null || product.getIsDeleted() == 1){
            return ResponseDTO.error(PRODUCT_NOT_EXIST,PRODUCT_NOT_EXIST.getMsg());
        }
        SkuEntity sku = skuMapper.selectById(addForm.getSkuId());
        if(sku == null || sku.getIsDeleted() == 1){
            return ResponseDTO.error(SKU_NOT_FOUND,SKU_NOT_FOUND.getMsg());
        }
        //获取商铺
        ShopEntity shop = shopMapper.selectById(product.getShopId());
        //检验库存
        if(sku.getStock() < addForm.getQuantity()){
            return ResponseDTO.error(SKU_STOCK_NOT_ENOUGH,SKU_STOCK_NOT_ENOUGH.getMsg());
        }
        //校验购物车数量是否超过上限
        if(currentCartCount >= MAX_CART_ITEMS){
            return ResponseDTO.error(OVER_MAX_CART,OVER_MAX_CART.getMsg());
        }
        //检验购物车中是否已经存在相同商品的信息
        ShopCartEntity existingCartItem = this.getOne(
                new LambdaQueryWrapper<ShopCartEntity>()
                        .eq(ShopCartEntity::getUserId,user.getId())
                        .eq(ShopCartEntity::getProductId,addForm.getProductId())
                        .eq(ShopCartEntity::getSkuId,addForm.getSkuId())
                        .eq(ShopCartEntity::getIsDeleted,0));
        if(existingCartItem != null){
            //如果存在，则更新数量
            int newQuantity = existingCartItem.getQuantity() + addForm.getQuantity();
            if (newQuantity > MAX_QUANTITY_PER_ITEM) {
                return ResponseDTO.error(OVER_MAX_CART_ITEM,OVER_MAX_CART_ITEM.getMsg());
            }
            existingCartItem.setQuantity(newQuantity)
                            .setTotalPrice(newQuantity*existingCartItem.getPrice() + existingCartItem.getTotalPrice())
                            .setUpdateTime(now());
            //如果之前是失效状态
            if(existingCartItem.getStatus() == INVALID){
                existingCartItem.setStatus(VALID);
            }
            this.updateById(existingCartItem);
            return ResponseDTO.success("商品数量已更新");
        } else {
            //如果不存在，创建新纪录
            ShopCartEntity cartItem = new ShopCartEntity();
            cartItem.setUserId(user.getId())
                    .setProductId(Long.valueOf(addForm.getProductId()))
                    .setSkuId(Long.valueOf(addForm.getSkuId()))
                    .setQuantity(addForm.getQuantity())
                    .setSpecText(sku.getSpecText())
                    .setPrice(sku.getPrice())  //显示sku的售价
                    .setTotalPrice(sku.getPrice()*addForm.getQuantity())
                    .setSelected(NOT_SELECT)
                    .setStatus(VALID)
                    .setCreateTime(now())
                    .setUpdateTime(now())
                    .setShopId(shop.getId())
                    .setIsDeleted(0);
            this.save(cartItem);
            return ResponseDTO.success("商品已添加到购物车");
        }
    }

    /*
    * 获取购物车分页列表
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<PageResult<ShopCartVO>> getCartProductList(Integer pageNum, Integer pageSize, Integer selectStatus) {
        //校验用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
       try {
           // 校验 selectStatus 参数
           if (selectStatus != null && selectStatus != SELECT.getValue() && selectStatus != NOT_SELECT.getValue()) {
               return ResponseDTO.error(PARAM_ERROR, "选择状态参数无效");
           }

           //查询当前用户的购物车记录
           LambdaQueryWrapper<ShopCartEntity> queryWrapper = new LambdaQueryWrapper<>();
           queryWrapper.eq(ShopCartEntity::getUserId, user.getId())
                   .eq(ShopCartEntity::getIsDeleted, 0)
                   .orderByDesc(ShopCartEntity::getCreateTime);

           // 根据选择状态过滤
           if (selectStatus != null) {
               queryWrapper.eq(ShopCartEntity::getSelected, selectStatus);
           }

           //分页查询购物车记录
           Page<ShopCartEntity> page = new Page<>(pageNum, pageSize);
           Page<ShopCartEntity> cartPage = this.page(page, queryWrapper);

           if (cartPage.getRecords().isEmpty()) {
               return ResponseDTO.ok(new PageResult<>());
           }
           //转换为vo并判断商品是否有效
           List<ShopCartVO> voList = cartPage.getRecords().stream()
                   .map(cartItem -> {
                       ShopCartVO vo = new ShopCartVO();
                       ProductEntity product = productMapper.selectById(cartItem.getProductId());
                       SkuEntity sku = skuMapper.selectById(cartItem.getSkuId());
                       ShopEntity shop = shopMapper.selectById(cartItem.getShopId());
                       //如果商品或sku不存在或已删除，设置为无效状态
                       if (product == null || product.getIsDeleted() == 1 || sku == null || sku.getIsDeleted() == 1) {
                           cartItem.setStatus(INVALID);
                           cartItem.setUpdateTime(now());
                           this.updateById(cartItem);
                           return null;
                       }
                       BeanUtil.copyProperties(cartItem, vo);
                       vo.setId(String.valueOf(cartItem.getId()))
                               .setProductId(String.valueOf(cartItem.getProductId()))
                               .setSkuId(String.valueOf(cartItem.getSkuId()))
                               ;

                       //判断商品是否失效
                       CartValidityResult validityResult  = checkProductValidity(cartItem);
                       vo.setStatus(validityResult.getStatus())
                         .setInvalidReason(validityResult.getInvalidReason());

                       //如果商品有效，获取商品详细信息
                       if (validityResult.getStatus() == VALID) {
                                 vo.setProductName(product.getTitle())
                                   .setMainImage(product.getMainImage())
                                   .setSkuSpecText(sku.getSpecText())
                                   .setStock(sku.getStock())
                                   .setTotalPrice(cartItem.getTotalPrice())
                                   .setPrice(cartItem.getPrice())
                                   .setQuantity(cartItem.getQuantity())
                                   .setSelected(cartItem.getSelected())
                                   .setShopName(shop.getShopName());
                       } else {
                           //商品失效时设置默认信息
                           vo.setProductName("该商品发生更改，现已失效，请及时清理")
                             .setPrice(null)
                             .setStock(null);

                       }
                       return vo;
                   }).toList();
           //创建分页结果
           PageResult<ShopCartVO> pageResult = PageResult.of(
                   cartPage.getCurrent(),
                   cartPage.getSize(),
                   cartPage.getTotal(),
                   cartPage.getPages(),
                   voList);

           return ResponseDTO.ok(pageResult);
       } catch (Exception e) {
           return ResponseDTO.error(GET_CART_LIST_FAILED,GET_CART_LIST_FAILED.getMsg());
       }
    }

     /*
     * 商品有效性检查结果类
     */
    @Data
    @AllArgsConstructor
    @Accessors(chain = true)
    private static class CartValidityResult {
        private CartStatusEnum status;
        private String invalidReason;
    }

    /*
    * 判断购物车商品是否失效
    * */
    private CartValidityResult checkProductValidity(ShopCartEntity cartItem) {
        try {
            // 1. 检查商品是否存在
            ProductEntity product = productMapper.selectById(cartItem.getProductId());
            if (product == null) {
                return new CartValidityResult(INVALID, "商品不存在");
            }

            // 2. 检查商品是否已删除
            if (product.getIsDeleted() == 1) {
                return new CartValidityResult(INVALID, "商品【" + product.getTitle() + "】已删除");
            }

            // 3. 检查商品是否上架
            if (product.getStatus() != ProductStatusEnum.SHELVES) {
                return new CartValidityResult(INVALID, "商品【" + product.getTitle() + "】未上架");
            }

            // 4. 检查SKU是否存在
            SkuEntity sku = skuMapper.selectById(cartItem.getSkuId());
            if (sku == null) {
                return new CartValidityResult(INVALID, "商品【" + product.getTitle() + "】的该规格不存在");
            }

            // 5. 检查SKU是否已删除
            if (sku.getIsDeleted() == 1) {
                return new CartValidityResult(INVALID, "商品【" + product.getTitle() + "】的该规格已删除");
            }

            // 6. 检查SKU是否上架
            if (sku.getStatus() != SkuStatusEnum.SHELVES) {
                return new CartValidityResult(INVALID, "商品【" + product.getTitle() + "】未上架");
            }

            // 7. 检查库存是否充足
            if (sku.getStock() < cartItem.getQuantity()) {
                return new CartValidityResult(INVALID, "商品【" + product.getTitle() + "】的库存不足");
            }

            // 8. 检查商铺的状态
            ShopEntity shop = shopMapper.selectById(product.getShopId());
            if(shop == null){
                return new CartValidityResult(INVALID, "商品【" + product.getTitle() + "】的商铺不存在");
            }
            if(shop.getIsDeleted() == 1){
                return new CartValidityResult(INVALID, "商品【" + product.getTitle() + "】的商铺已注销");
            }
            if(shop.getStatus() == FROZE || shop.getStatus() == CANCELLED || shop.getStatus() == NOT_OPEN){
                return new CartValidityResult(INVALID, "商品【" + product.getTitle() + "】的商铺已被冻结");
            }

            // 9. 检查商品sku的规格是否发生变更
            if(!cartItem.getSpecText().equals(sku.getSpecText())){
                return new CartValidityResult(INVALID, "商品【" + product.getTitle() + "】的规格已变更");
            }

            // 10. 检查商品价格是否发生变更
            if(!cartItem.getPrice().equals(sku.getPrice())){
                return new CartValidityResult(INVALID, "商品【" + product.getTitle() + "】的价格已变更");
            }

            return new CartValidityResult(VALID, "商品有效");

        } catch (Exception e) {
            //log.error("检查商品有效性失败, cartItemId: {}", cartItem.getId(), e);
            return new CartValidityResult(INVALID, "检查商品有效性失败");
        }
    }



    /*
    * 修改购物车中指定商品的数量
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> updateQuantity(ShopCartUpdateForm updateForm) {
        //校验用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        //校验数量是否合法
        if(updateForm.getQuantity() == null || updateForm.getQuantity() <= 0){
            return ResponseDTO.error(QUANTITY_INVALID,"商品数量必须大于0");
        }
        if(updateForm.getQuantity() > MAX_QUANTITY_PER_ITEM){
            return ResponseDTO.error(OVER_MAX_CART_ITEM,OVER_MAX_CART_ITEM.getMsg());
        }
        //使用悲观锁查询购物车记录，防止并发修改
        ShopCartEntity cartItem = this.getOne(
                new LambdaQueryWrapper<ShopCartEntity>()
                        .eq(ShopCartEntity::getId, updateForm.getCartId())
                        .eq(ShopCartEntity::getUserId, user.getId())
                        .eq(ShopCartEntity::getIsDeleted, 0)
                        .last("FOR UPDATE") //MySQL悲观锁
        );
        if(cartItem == null || cartItem.getIsDeleted() == 1){
            return ResponseDTO.error(GET_CART_ITEM_FAILED,GET_CART_ITEM_FAILED.getMsg());
        }
        if(cartItem.getStatus() == INVALID){
            return ResponseDTO.error(CART_ITEM_INVALID,CART_ITEM_INVALID.getMsg());
        }
        //实时校验商品信息
        ProductEntity product = productMapper.selectById(cartItem.getProductId());
        if(product == null || product.getIsDeleted() == 1 || product.getStatus() != ProductStatusEnum.SHELVES){
            cartItem.setStatus(INVALID);
            cartItem.setUpdateTime(now());
            this.updateById(cartItem);
            return ResponseDTO.error(PRODUCT_NOT_EXIST,"商品已下架或不存在");
        }
        //实时校验SKU信息
        SkuEntity sku = skuMapper.selectById(cartItem.getSkuId());
        if(sku == null || sku.getIsDeleted() == 1 || sku.getStatus() != SkuStatusEnum.SHELVES){
            cartItem.setStatus(INVALID);
            cartItem.setUpdateTime(now());
            this.updateById(cartItem);
            return ResponseDTO.error(SKU_NOT_FOUND,"商品规格已下架或不存在");
        }
        //实时校验库存(库存主要为sku的库存)
        if(sku.getStock() < updateForm.getQuantity()){
            return ResponseDTO.error(SKU_STOCK_NOT_ENOUGH,
                    String.format("商品库存不足，当前库存：%d", sku.getStock()));
        }
        //获取最新价格（防止价格变动）
        double currentPrice = sku.getPrice();
        if(!cartItem.getPrice().equals(currentPrice)){
            cartItem.setStatus(INVALID)
                    .setUpdateTime(now());
            this.updateById(cartItem);
            return ResponseDTO.error(PRICE_CHANGED,"商品已无效，商品价格已变动");
        }
        //更新商品数量
        cartItem.setUpdateTime(now())
                .setQuantity(updateForm.getQuantity())
               .setTotalPrice(cartItem.getPrice() * updateForm.getQuantity());
        boolean updateResult = this.updateById(cartItem);
        if(updateResult){
            return ResponseDTO.ok("商品数量修改成功");
        } else {
    //log.error("修改购物车数量失败，cartId: {}, userId: {}, quantity: {}",updateForm.getCartId(), user.getId(), updateForm.getQuantity());
            return ResponseDTO.error(UPDATE_CART_QUANTITY_FAILED,UPDATE_CART_QUANTITY_FAILED.getMsg());
        }
    }

    /*
    * 删除购物车中的指定商品
    * */
    @Override
    public ResponseDTO<String> removeFromCart(String cartId) {
        //校验用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        //校验购物车中商品记录是否存在
        ShopCartEntity cartItem = this.shopCartMapper.selectById(cartId);
        if(cartItem == null || cartItem.getIsDeleted() == 1){
            return ResponseDTO.error(GET_CART_ITEM_FAILED,GET_CART_ITEM_FAILED.getMsg());
        }
        //进行移除操作
        int isDeleted = shopCartMapper.deleteCartItem(cartId);
        if(isDeleted == 0){
            return ResponseDTO.error(REMOVE_CART_ITEM_FAILED,REMOVE_CART_ITEM_FAILED.getMsg());
        }
        return ResponseDTO.ok("移除成功");
    }

    /*
    * 批量删除购物车中的商品
    * */
    @Override
    public ResponseDTO<String> batchRemoveFromCart(List<String> cartIds) {
        //参数校验
        if (CollectionUtils.isEmpty(cartIds)) {
            return ResponseDTO.error(PARAM_ERROR, "产品ID列表不能为空");
        }
        //校验用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        //批量查询cartItem
        List<ShopCartEntity> cartItemList = shopCartMapper.selectBatchIds(cartIds);
        if (CollectionUtils.isEmpty(cartItemList)) {
            return ResponseDTO.error(GET_CART_ITEM_FAILED, GET_CART_ITEM_FAILED.getMsg());
        }
        //验证商品归属和状态
        List<Long> validProductIds = new ArrayList<>();
        for (ShopCartEntity shopCart : cartItemList) {
            validProductIds.add(shopCart.getId());
        }
        //如果没有可删除的商品，返回错误
        if (CollectionUtils.isEmpty(validProductIds)) {
            return ResponseDTO.error(REMOVE_CART_ITEM_FAILED, REMOVE_CART_ITEM_FAILED.getMsg());
        }
        //批量更新商品状态
        int updateCount = shopCartMapper.updateBatchByIds(validProductIds);
        if(updateCount == 0){
            return ResponseDTO.error(REMOVE_CART_ITEM_FAILED, REMOVE_CART_ITEM_FAILED.getMsg());
        }
        return ResponseDTO.ok("成功删除" + updateCount + "个条目");
    }

    /*
    * 清空购物车
    * */
    @Override
    public ResponseDTO<String> clearCart() {
        //校验用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        //校验用户购物车中是否含有商品
        LambdaQueryWrapper<ShopCartEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopCartEntity::getIsDeleted, 0)
                    .eq(ShopCartEntity::getUserId, user.getId());
        Long count = shopCartMapper.selectCount(queryWrapper);
        if(count == 0){
            return ResponseDTO.error(NO_ITEM_IN_YOUR_CART,NO_ITEM_IN_YOUR_CART.getMsg());
        }
        //获取用户目前所有的购物车条目
        LambdaUpdateWrapper<ShopCartEntity> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(ShopCartEntity::getIsDeleted, 0)
                     .eq(ShopCartEntity::getUserId, user.getId())
                     .set(ShopCartEntity::getIsDeleted,1)
                     .set(ShopCartEntity::getUpdateTime,now());
        //清空购物车
        int updateCount = shopCartMapper.update(null,updateWrapper);
        if(updateCount == 0){
            return ResponseDTO.error(CLEAR_CART_FAILED, CLEAR_CART_FAILED.getMsg());
        }
        return ResponseDTO.ok("清空购物车成功");
    }

    /*
    * 获取购物车中商品的数量
    * */
    @Override
    public ResponseDTO<Integer> getCartCount() {
        //校验用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        //查询有效且未删除的购物车商品数量
        LambdaQueryWrapper<ShopCartEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopCartEntity::getUserId, user.getId())
                    .eq(ShopCartEntity::getIsDeleted, 0)
                    .eq(ShopCartEntity::getStatus, VALID);
        Long count = shopCartMapper.selectCount(queryWrapper);
        return ResponseDTO.ok(count.intValue());
    }

    /*
    * 获取购物车中选中商品的总价格(不含优惠)
    * */
    @Override
    public ResponseDTO<Double> getSelectedTotalPrice() {
        //校验用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        //查询有效的购物车条目
        LambdaQueryWrapper<ShopCartEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopCartEntity::getIsDeleted, 0)
                    .eq(ShopCartEntity::getStatus,VALID)
                    .eq(ShopCartEntity::getSelected,SELECT)
                    .eq(ShopCartEntity::getUserId, user.getId());
        List<ShopCartEntity> shopCartList = shopCartMapper.selectList(queryWrapper);
        if(CollectionUtils.isEmpty(shopCartList)){
            return ResponseDTO.ok(0.0);
        }
        //计算总价
        double totalPrice = shopCartList.stream()
                .mapToDouble(ShopCartEntity::getTotalPrice)
                .sum();
        return ResponseDTO.ok(totalPrice);
    }

    /*
    * 获取购物车中选中商品的总价格(包含优惠券)
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<Double> getTotalPriceWithCoupon() {
        //校验用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        //获取选中商品的总价格
        ResponseDTO<Double> totalPriceResponse = getSelectedTotalPrice();
        if(totalPriceResponse.getData().isNaN()){
            return ResponseDTO.ok(totalPriceResponse.getData());
        }
        double totalPrice = totalPriceResponse.getData();

        //如果总价为0，直接返回
        if(totalPrice == 0){
            return ResponseDTO.ok(0.0);
        }

        //获取用户购物车条目信息
        LambdaQueryWrapper<ShopCartEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopCartEntity::getIsDeleted, 0)
                    .eq(ShopCartEntity::getStatus,VALID)
                    .eq(ShopCartEntity::getUserId, user.getId())
                    .eq(ShopCartEntity::getSelected,SELECT);
        List<ShopCartEntity> shopCartItemList = shopCartMapper.selectList(queryWrapper);

        // 获取用户所拥有的优惠券(可用的商铺优惠券)  若无任何优惠券 直接返回总价
        List<Long> userCouponsIds = userCouponsMapper.getUserShopCouponIds(user.getId());
        if(CollectionUtils.isEmpty(userCouponsIds)){
            return ResponseDTO.ok(totalPrice);
        }
        //查询优惠券信息
        List<ShopCouponsEntity> shopCouponsEntityList = shopCouponsMapper.selectBatchIds(userCouponsIds);

        //计算经过优惠后的商品总价格(这里的优惠以用户拥有优惠券所能 优惠的最大额度 为基准)
        double totalPriceByCoupons = getTotalPriceByCoupons(totalPrice,shopCartItemList, shopCouponsEntityList);
        if(totalPriceByCoupons < 0){
            return ResponseDTO.ok(0.0);
        }
        return ResponseDTO.ok(totalPriceByCoupons);
    }

    //计算经过优惠后的商品总价格
    private double getTotalPriceByCoupons(double totalPrice, List<ShopCartEntity> shopCartItemList, List<ShopCouponsEntity> shopCouponsEntityList) {
        //参数校验
        if (CollectionUtils.isEmpty(shopCartItemList) || CollectionUtils.isEmpty(shopCouponsEntityList)) {
            return totalPrice;
        }
        double maxTotalDiscount = 0;

        //遍历购物车条目，计算每个条目上的优惠券优惠
        for(ShopCartEntity shopCartItem : shopCartItemList){
            //获取商品信息
            ProductEntity productEntity = productMapper.selectById(shopCartItem.getProductId());
            //获取该商品下所有能够使用的优惠券
            List<ShopCouponsEntity> productCouponsList = getAllProductCoupons(productEntity, shopCouponsEntityList);
            //遍历优惠券列表，计算每个优惠券的优惠力度
              double maxDiscount = 0;
            for(ShopCouponsEntity shopCouponsEntity : productCouponsList){
                //获取最大优惠力度
                double discount = getMaxDiscountByCoupons(shopCartItem,productEntity, shopCouponsEntity);
                maxDiscount = Math.max(maxDiscount, discount);
            }
            //累加最大优惠力度
            maxTotalDiscount += maxDiscount;
        }
        //计算总优惠
        BigDecimal totalPriceBig = BigDecimal.valueOf(totalPrice);
        BigDecimal maxTotalDiscountBig = BigDecimal.valueOf(maxTotalDiscount);
        BigDecimal result = totalPriceBig.subtract(maxTotalDiscountBig).setScale(2, RoundingMode.HALF_UP);
        return result.doubleValue();
    }

    //获取该商品下所有能够使用的优惠券
    private List<ShopCouponsEntity> getAllProductCoupons(ProductEntity productEntity, List<ShopCouponsEntity> shopCouponsEntityList) {
        //参数校验
        if (productEntity == null || CollectionUtils.isEmpty(shopCouponsEntityList)) {
            return Collections.emptyList();
        }

        //遍历优惠券列表，筛选出商品符合条件的优惠券
           //条件：获取商品类型
                 //若类型为父级类别 获取该父级类别下所有能用的优惠券(即applicableType为父级类别id)
                 //若类型为子级类别
                     //获取其父级类别 及其下所有能用的优惠券
                     //获取该子级类别下所有能用优惠券
        //获取商品的类别
        Long productTypeId = productEntity.getTypeId();
           //获取该类别下所有能用的优惠券
           LambdaQueryWrapper<ShopCouponsEntity> queryWrapper = new LambdaQueryWrapper<>();
           queryWrapper.eq(ShopCouponsEntity::getUsedToShop, productTypeId)
                       .eq(ShopCouponsEntity::getStatus, ENABLE)
                       .eq(ShopCouponsEntity::getIsDeleted,0);
           List<ShopCouponsEntity> couponsList = shopCouponsMapper.selectList(queryWrapper);
           if(CollectionUtils.isEmpty(couponsList)){
               return Collections.emptyList();
           }
        //判断是否为子级类别 不是则返回父级类别
        ProductTypeEntity productTypeEntity = productTypeMapper.selectById(productTypeId);
        if(productTypeEntity.getParentId() != 0){  //为子级类别
            //获取其父级类别
            Long parentTypeId = productTypeEntity.getParentId();
            //获取该父级类别下所有能用的优惠券
            LambdaQueryWrapper<ShopCouponsEntity> queryWrapperParent = new LambdaQueryWrapper<>();
            queryWrapperParent.eq(ShopCouponsEntity::getUsedToShop, parentTypeId)
                              .eq(ShopCouponsEntity::getStatus, ENABLE)
                              .eq(ShopCouponsEntity::getIsDeleted,0);
            List<ShopCouponsEntity> parentCouponsList = shopCouponsMapper.selectList(queryWrapperParent);
            if(CollectionUtils.isEmpty(parentCouponsList)){
                return Collections.emptyList();
            }
            //合并两个列表
            couponsList.addAll(parentCouponsList);
            return couponsList;
        }
        return couponsList;
    }

    //计算不同优惠券的优惠力度(返回优惠力度最大的)
    private double getMaxDiscountByCoupons(ShopCartEntity shopCartEntity,ProductEntity productEntity, ShopCouponsEntity shopCouponsEntity) {
        //参数校验
        if (productEntity == null || shopCouponsEntity == null) {
              return 0;
        }
        //1.获取优惠券折扣类型
        DiscountTypeEnum couponsType = shopCouponsEntity.getDiscountType();
           //获取使用该优惠券的最低金额
        Double minAmount = shopCouponsEntity.getMinAmount();
           //获取购物车的条目总金额
        Double totalPrice = shopCartEntity.getTotalPrice();
           //判断是否满足最低金额要求
        if(totalPrice < minAmount){
            return 0;
        }
        //2.计算折扣力度
           // 满减类型
        if(couponsType == FULL_MINUS){
           // 获取优惠券满减金额 计算折扣力度
            return shopCouponsEntity.getDiscount();
        }
           // 折扣类型
        else if (couponsType == DISCOUNT) {
            // 获取折扣比例
            Double discountRatio = shopCouponsEntity.getDiscount();
            // 参数校验
            if(discountRatio == null || discountRatio <= 0 || discountRatio > 1){
                return 0;
            }
            // 计算折扣力度
            return totalPrice * (1 - discountRatio);
        }
        return 0;
    }


    /*
    * 选中购物车中的商品
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> selectItem(ShopCartSelectForm selectForm) {
        //校验用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        //校验购物车条目是否存在
        ShopCartEntity cartItem = shopCartMapper.selectById(selectForm.getCartId());
        if(cartItem == null || cartItem.getIsDeleted() == 1){
            return ResponseDTO.error(GET_CART_ITEM_FAILED, GET_CART_ITEM_FAILED.getMsg());
        }
        //校验商品是否有效(无效的商品不允许被选中)
        if(cartItem.getStatus() == INVALID){
            return ResponseDTO.error(CART_ITEM_INVALID, CART_ITEM_INVALID.getMsg());
        }
        //更新购物车条目状态
        LambdaUpdateWrapper<ShopCartEntity> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(ShopCartEntity::getId, Long.parseLong(selectForm.getCartId()))
                     .eq(ShopCartEntity::getUserId, user.getId())
                     .eq(ShopCartEntity::getIsDeleted, 0)
                     .eq(ShopCartEntity::getStatus, VALID)
                     .set(ShopCartEntity::getSelected, selectForm.getSelected());
        int updateCount = shopCartMapper.update(null,updateWrapper);
        if(updateCount == 0){
            if(selectForm.getSelected() == SELECT){
                return ResponseDTO.error(SELECT_CART_ITEM_FAILED, SELECT_CART_ITEM_FAILED.getMsg());
            }else {
                return ResponseDTO.error(UNSELECT_CART_ITEM_FAILED, UNSELECT_CART_ITEM_FAILED.getMsg());
            }
        }
        if (selectForm.getSelected() == SELECT){
            return ResponseDTO.ok("选中成功");
        }
        return ResponseDTO.ok("取消选中成功");
    }

    /*
    * 批量选中购物车中的商品
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> batchSelect(List<String> cartIds, Integer selected) {
        //校验用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        //校验购物车条目是否存在
        List<ShopCartEntity> cartItemList = shopCartMapper.selectBatchIds(cartIds);
        if(CollectionUtils.isEmpty(cartItemList)){
            return ResponseDTO.error(GET_CART_ITEM_FAILED, GET_CART_ITEM_FAILED.getMsg());
        }
        //校验商品是否有效(无效的商品不允许被选中)
        List<Long> validProductIds = new ArrayList<>();
        for (ShopCartEntity shopCart : cartItemList) {
            if(shopCart.getStatus() == INVALID){
                return ResponseDTO.error(CART_ITEM_INVALID, CART_ITEM_INVALID.getMsg());
            }
            validProductIds.add(shopCart.getId());
        }
        //更新购物车条目状态
        LambdaUpdateWrapper<ShopCartEntity> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.in(ShopCartEntity::getId, validProductIds)
                     .eq(ShopCartEntity::getUserId, user.getId())
                     .eq(ShopCartEntity::getIsDeleted, 0)
                     .eq(ShopCartEntity::getStatus, VALID)
                     .set(ShopCartEntity::getSelected, selected);
        int updateCount = shopCartMapper.update(null,updateWrapper);
        if(updateCount == 0){
            if(selected == SELECT.getValue()){
                return ResponseDTO.error(SELECT_CART_ITEM_FAILED, SELECT_CART_ITEM_FAILED.getMsg());
            } else {
                return ResponseDTO.error(UNSELECT_CART_ITEM_FAILED, UNSELECT_CART_ITEM_FAILED.getMsg());
            }
        }
        if(selected == SELECT.getValue()){
            return ResponseDTO.ok("批量选中成功");
        }
        return ResponseDTO.ok("批量取消选中成功");
    }

    /*
    * 全选/取消全选购物车中的商品
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> selectAll(Integer selected) {
        //校验用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        //校验用户购物车中是否含有商品
        LambdaQueryWrapper<ShopCartEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopCartEntity::getIsDeleted, 0)
                    .eq(ShopCartEntity::getUserId, user.getId())
                    .eq(ShopCartEntity::getStatus, VALID);
        Long count = shopCartMapper.selectCount(queryWrapper);
        if(count == 0){
            return ResponseDTO.error(SELECT_ALL_CART_ITEMS_FAILED,SELECT_ALL_CART_ITEMS_FAILED.getMsg());
        }
        //更新有效的购物车条目
        LambdaUpdateWrapper<ShopCartEntity> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(ShopCartEntity::getUserId, user.getId())
                     .eq(ShopCartEntity::getIsDeleted, 0)
                     .eq(ShopCartEntity::getStatus, VALID)
                     .set(ShopCartEntity::getSelected, selected);
        int updateCount = shopCartMapper.update(null, updateWrapper);
        if(updateCount == 0){
            if(selected == SELECT.getValue()){
                return ResponseDTO.error(SELECT_ALL_CART_ITEMS_FAILED, SELECT_ALL_CART_ITEMS_FAILED.getMsg());
            } else {
                return ResponseDTO.error(UNSELECT_ALL_CART_ITEMS_FAILED, UNSELECT_ALL_CART_ITEMS_FAILED.getMsg());
            }
        }
        if(selected == SELECT.getValue()){
            return ResponseDTO.ok("全选成功");
        }
        return ResponseDTO.ok("取消全选成功");
    }


}
