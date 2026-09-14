package com.petlife.life.front.module.shop.module_market.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.life.front.module.shop.module_market.domain.entity.ShopCouponsEntity;
import com.petlife.life.front.module.shop.module_market.domain.entity.ShopUserCouponsEntity;
import com.petlife.life.front.module.shop.module_market.domain.form.ShopCouponAddForm;
import com.petlife.life.front.module.shop.module_market.domain.form.ShopCouponForm;
import com.petlife.life.front.module.shop.module_market.domain.form.ShopCouponUpdateForm;
import com.petlife.life.front.module.shop.module_market.domain.form.UserCouponForm;
import com.petlife.life.front.module.shop.module_market.domain.vo.ShopCouponVO;
import com.petlife.life.front.module.shop.module_market.domain.vo.UserCouponVO;
import com.petlife.life.front.module.shop.module_market.mapper.ShopCouponsMapper;
import com.petlife.life.front.module.shop.module_market.mapper.ShopUserCouponsMapper;
import com.petlife.life.front.module.shop.module_market.service.IShopCouponsService;
import com.petlife.life.front.module.shop.module_market.util.CouponCodeGenerator;
import com.petlife.life.front.module.shop.module_product.domain.entity.ProductEntity;
import com.petlife.life.front.module.shop.module_product.domain.entity.ProductTypeEntity;
import com.petlife.life.front.module.shop.module_product.domain.entity.ShopEntity;
import com.petlife.life.front.module.shop.module_product.domain.vo.ProductTypeVO;
import com.petlife.life.front.module.shop.module_product.enums.StatusEnum;
import com.petlife.life.front.module.shop.module_product.mapper.ProductMapper;
import com.petlife.life.front.module.shop.module_product.mapper.ProductTypeMapper;
import com.petlife.life.front.module.shop.module_product.mapper.ShopMapper;
import com.petlife.life.front.module.user.domain.entity.UserCoupons;
import com.petlife.life.front.module.user.domain.vo.UserVO;
import com.petlife.life.front.module.user.enums.couponStatusEnum;
import com.petlife.life.front.module.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import static com.petlife.base.common.code.ShopErrorCode.*;
import static com.petlife.base.common.code.UserErrorCode.LOGIN_STATE_INVALID;
import static com.petlife.base.common.util.PageUtil.convert2PageResult;
import static com.petlife.life.front.module.shop.module_market.enums.CouponTypeEnum.SHOP_COUPONS;
import static com.petlife.life.front.module.user.enums.UserRoleEnum.*;
import static java.util.concurrent.TimeUnit.SECONDS;

/**
 * <p>
 * ShopCouponsServiceImpl
 * </p>
 *
 * @author han
 * @Date 2026/4/12 21:26
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ShopCouponsServiceImpl extends ServiceImpl<ShopCouponsMapper,ShopCouponsEntity> implements IShopCouponsService {

        private final ShopCouponsMapper shopCouponsMapper;
        private final UserMapper userMapper;
        private final ShopMapper shopMapper;
        private final ProductMapper productMapper;
        private final ProductTypeMapper productTypeMapper;
        private final ShopUserCouponsMapper shopUserCouponsMapper;
        private final StringRedisTemplate stringRedisTemplate;



        /*
        * 获取我的优惠券列表(用户端)
        * */
        @Override
        @Transactional(rollbackFor = Exception.class)
        public ResponseDTO<PageResult<UserCouponVO>> getMyCouponsByUser(UserCouponForm userCouponForm) {
               // 校验用户是否登录
               UserVO user = UserHolder.getUser();
               if (user == null) {
                   return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
               }
               // 查询优惠券列表
               Page<UserCouponVO> page = new Page<>(userCouponForm.getPageNum(),userCouponForm.getPageSize());
               IPage<UserCouponVO> resultPage = shopCouponsMapper.getMyCouponsByUser(page,user.getId(),userCouponForm);

               if(resultPage == null){
                   return ResponseDTO.ok(
                           convert2PageResult(new Page<>(userCouponForm.getPageNum(), userCouponForm.getPageSize()), null));
               }

               PageResult<UserCouponVO> pageResult = PageResult.of(
                       userCouponForm.getPageNum(),
                       userCouponForm.getPageSize(),
                       resultPage.getTotal(),
                       resultPage.getPages(),
                       resultPage.getRecords()
               );

               return ResponseDTO.ok(pageResult);
        }


        /*
        * 用户批量删除优惠券(用户端)
        * 不限制优惠券状态  都可以进行软删除
        * */
        @Override
        @Transactional(rollbackFor = Exception.class)
        public ResponseDTO<String> deleteCouponsByUser(List<String> myCouponIdList) {
               // 校验用户是否登录
               UserVO user = UserHolder.getUser();
               if (user == null) {
                   return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
               }

            LambdaQueryWrapper<ShopUserCouponsEntity> queryWrapper = new LambdaQueryWrapper<>();
               queryWrapper.in(ShopUserCouponsEntity::getId, myCouponIdList)
                           .eq(ShopUserCouponsEntity::getIsDeleted, 0)
                           .eq(ShopUserCouponsEntity::getUserId, user.getId());
               List<ShopUserCouponsEntity> shopUserCouponsList = shopUserCouponsMapper.selectList(queryWrapper);

               if(shopUserCouponsList.isEmpty()) {
                   return ResponseDTO.fail("您还未选择需要删除的优惠券");
               }

               // 批量删除优惠券
            int batchDeleted = shopUserCouponsMapper.deleteBatchByIds(myCouponIdList);
               if(batchDeleted < 0){
                   return ResponseDTO.fail("批量删除失败");
               }
               return ResponseDTO.ok("批量删除成功");
        }


        /*
        * 领取优惠券(用户端)
        * 一、条件判断规则：
          1. 优惠券必须处于启用状态
        * 2. 优惠券必须在有效期内（当前时间 >= startTime 且 <= endTime）
        * 3. 优惠券还有剩余库存（receiveCount < totalCount）
        * 4. 用户未达到限领数量（perLimit）
        *
        * 二、并发问题
        * 1.超领问题：
        * 100 个人同时点领取，库存只有 10 张 → 会超发
          解决：分布式锁 + SQL 原子更新
        * 2.重复领取问题：
        * 用户疯狂点按钮，一秒领 5 次
          解决：前端防重 + 后端锁 + 唯一索引

        * 三、幂等性问题
        *   1. Redis 原子计数器防止重复提交
        *   2. 数据库唯一索引防止重复插入
        *   3. 分布式锁内二次校验限领数量
        *   4. 事务保证数据一致性
        *   5. 捕获唯一索引冲突异常，返回友好提示
        *
        *   用户请求
             ↓
           【1】基础校验（登录、参数）
             ↓
           【2】短期幂等锁（3秒）
             ├─ SETNX coupon:receive:idempotent:{uid}:{cid}
             └─ 失败 → "请勿重复点击"
             ↓
           【3】查询优惠券（状态、有效期）
             ↓
           【4】用户级分布式锁（10秒）
             ├─ SETNX coupon:user:lock:{uid}:{cid}
             └─ 失败 → "正在处理，请勿重复操作"
             ↓
           【5】锁内二次校验
             ├─ 总库存充足？
             └─ 用户未超限领？ ← 关键！在锁内执行
             ↓
           【6】计算过期时间
             ↓
           【7】插入用户优惠券
             ├─ INSERT INTO user_coupons
             └─ 捕获 DuplicateKeyException
             ↓
           【8】原子更新库存
             ├─ UPDATE ... SET receive_count = receive_count + 1
             └─ 失败 → 删除用户优惠券
             ↓
           【9】释放锁
             ├─ 删除用户级锁
             └─ 删除短期幂等锁
             ↓
           返回成功
                   */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> receiveCoupon(String couponId){

        // 校验用户是否登录
        UserVO user = UserHolder.getUser();
        if (user == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }

        Long userId = user.getId();

        // 2.1(短期幂等性)使用 Redis 防止用户短时间内重复点击（3秒窗口期）
        String idempotentKey = "coupon:receive:idempotent:" + userId + ":" + couponId;
        Boolean isLocked = stringRedisTemplate.opsForValue()
                .setIfAbsent(idempotentKey, "1", 3,SECONDS);
        if (Boolean.FALSE.equals(isLocked)) {
            return ResponseDTO.fail("请勿重复点击，请稍后重试");
        }

      try{
        // 3.1查询优惠券是否存在
        ShopCouponsEntity coupon = shopCouponsMapper.selectById(couponId);
        if (coupon == null) {
            return ResponseDTO.error(COUPON_NOT_EXIST, COUPON_NOT_EXIST.getMsg());
        }

        // 3.2校验优惠券是否已删除
        if (coupon.getIsDeleted() != null && coupon.getIsDeleted() == 1) {
            return ResponseDTO.error(COUPON_DELETED, COUPON_DELETED.getMsg());
        }

        // 3.3校验优惠券状态（必须是启用状态）
        if (coupon.getStatus() != StatusEnum.ENABLE) {
            return ResponseDTO.error(COUPON_NOT_ENABLED, COUPON_NOT_ENABLED.getMsg());
        }

        // 3.4校验优惠券是否在有效期内
        LocalDateTime now = LocalDateTime.now();
        if (coupon.getStartTime() != null && now.isBefore(coupon.getStartTime())) {
            return ResponseDTO.error(COUPON_NOT_YET_EFFECTIVE_YET, COUPON_NOT_YET_EFFECTIVE_YET.getMsg());
        }
        if (coupon.getEndTime() != null && now.isAfter(coupon.getEndTime())) {
            return ResponseDTO.error(COUPON_EXPIRED_YET, COUPON_EXPIRED_YET.getMsg());
        }

        // 4.1获取分布式锁，锁定该用户对该优惠券的操作
        String lockKey = "coupon:user:lock:" + userId + ":" + couponId;
        Boolean locked = stringRedisTemplate.opsForValue()
                .setIfAbsent(lockKey, "1", 10,SECONDS);
        if (Boolean.FALSE.equals(locked)) {
            return ResponseDTO.fail("正在处理您的领取请求，请勿重复操作");
        }

        try {

            // 5.1 再次查询优惠券最新状态（防止锁等待期间状态变化）
            ShopCouponsEntity latestCoupon = shopCouponsMapper.selectById(couponId);
            if (latestCoupon == null) {
                return ResponseDTO.error(COUPON_NOT_EXIST, COUPON_NOT_EXIST.getMsg());
            }

            // 5.2 校验总库存
            long receiveCount = latestCoupon.getReceiveCount() != null ? latestCoupon.getReceiveCount() : 0L;
            Long totalCount = latestCoupon.getTotalCount();

            if (totalCount != null && totalCount > 0) {
                if (receiveCount >= totalCount) {
                    return ResponseDTO.error(COUPON_NOT_ENOUGH_COUNT_YET, COUPON_NOT_ENOUGH_COUNT_YET.getMsg());
                }
            }

            // 5.3 校验用户限领数量（在锁内执行，保证原子性）
            Integer perLimit = latestCoupon.getPerLimit();
            if (perLimit != null && perLimit > 0) {
                // 查询用户已领取该优惠券的数量（包括已使用、未使用、已过期的）
                LambdaQueryWrapper<ShopUserCouponsEntity> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(ShopUserCouponsEntity::getUserId, userId)
                            .eq(ShopUserCouponsEntity::getCouponId, couponId)
                            .eq(ShopUserCouponsEntity::getIsDeleted, 0);

                long userReceivedCount = shopUserCouponsMapper.selectCount(queryWrapper);

                if (userReceivedCount >= perLimit) {
                    return ResponseDTO.fail("您已达到该优惠券的限领数量（" + perLimit + "张）");
                }
            }

            // 6.1 计算优惠券过期时间
            LocalDateTime expireTime;
            if (latestCoupon.getValidDays() != null && latestCoupon.getValidDays() > 0) {
                // 优先级1：使用有效天数（从领取时开始计算）
                expireTime = now.plusDays(latestCoupon.getValidDays());
            } else if (latestCoupon.getEndTime() != null) {
                // 优先级2：使用优惠券的固定失效时间
                expireTime = latestCoupon.getEndTime();
            } else {
                // 优先级3：默认30天后过期
                expireTime = now.plusDays(30);
            }

            // 7.1 创建用户优惠券记录
            ShopUserCouponsEntity userCoupon = new ShopUserCouponsEntity();
            userCoupon.setUserId(userId)
                      .setCouponId(Long.valueOf(couponId))
                      .setStatus(couponStatusEnum.UNUSED)
                      .setReceiveTime(now)
                      .setExpireTime(expireTime)
                      .setCreateTime(now)
                      .setUpdateTime(now);

            try {
                int insertResult = shopUserCouponsMapper.insert(userCoupon);
                if (insertResult <= 0) {
                    return ResponseDTO.error(COUPON_RECEIVE_FAILED,COUPON_RECEIVE_FAILED.getMsg());
                }
            } catch (DuplicateKeyException e) {
                // 捕获唯一索引冲突异常（理论上不会发生，因为有锁和前置校验）
                log.warn("用户{}重复领取优惠券{}", userId, couponId);
                return ResponseDTO.error(COUPON_RECEIVE_FAILED,COUPON_RECEIVE_FAILED.getMsg());
            }

            // 8.1 原子更新优惠券库存 使用 SQL 原子操作更新领取数量，防止并发超领
            LambdaUpdateWrapper<ShopCouponsEntity> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(ShopCouponsEntity::getId, couponId)
                        .ge(ShopCouponsEntity::getTotalCount, 0) // 确保总数>=0
                        .setSql("receive_count = receive_count + 1")
                        .set(ShopCouponsEntity::getUpdateTime, now);

            int updateResult = shopCouponsMapper.update(null, updateWrapper);
            if (updateResult <= 0) {
                // 如果更新失败，回滚用户优惠券记录
                shopUserCouponsMapper.deleteById(userCoupon.getId());
                return ResponseDTO.error(COUPON_RECEIVE_FAILED,COUPON_RECEIVE_FAILED.getMsg());
            }

             return ResponseDTO.success("优惠券领取成功");

        } finally {
            // 释放分布式锁
            stringRedisTemplate.delete(lockKey);
        }
    } finally {
           // 释放幂等性锁
           stringRedisTemplate.delete(idempotentKey);
    }
}

    /*
     * 获取优惠券详情(依据身份的不同展示不同的信息)
     * */
     @Override
     @Transactional(rollbackFor = Exception.class)
     public ResponseDTO<?> getCouponDetail(String couponId){
          //  校验用户是否登录
         UserVO user = UserHolder.getUser();
         if(user == null){
             return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
         }

         // 获取用户身份
         Long roleId = userMapper.getRoleIdByUserId(user.getId());
         if(Objects.equals(roleId, REGULAR_USER.getValue()) || Objects.equals(roleId, ADMIN.getValue())){
             UserCouponVO userCouponVO = shopCouponsMapper.getUserCouponVOById(couponId);
             if(userCouponVO == null){
                 return ResponseDTO.error(COUPON_NOT_EXIST, COUPON_NOT_EXIST.getMsg());
             }
             return ResponseDTO.success(userCouponVO);
         }
         else if(Objects.equals(roleId, VERIFIED_USER.getValue()) || Objects.equals(roleId, ADMIN.getValue())){
             ShopCouponVO shopCouponVO = shopCouponsMapper.getShopCouponVOById(couponId);
             if(shopCouponVO == null){
                 return ResponseDTO.error(COUPON_NOT_EXIST, COUPON_NOT_EXIST.getMsg());
             }
             return ResponseDTO.success(shopCouponVO);
         }
        else{
            return ResponseDTO.fail("您没有权限查看该优惠券详情");
         }
     }



        /*
        * 创建优惠券(商户端)
        * */
        @Override
        @Transactional(rollbackFor = Exception.class)
        public ResponseDTO<String> createCouponByShop(ShopCouponAddForm shopCouponAddForm) {
           // 校验用户是否登录
           UserVO user = UserHolder.getUser();
           if(user == null){
               return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
           }
           // 获取用户的店铺id
           Long shopId = userMapper.getShopId(user.getId());
           // 校验店铺是否存在
            ShopEntity shopEntity = shopMapper.selectById(shopId);
            if(shopEntity == null){
                return ResponseDTO.error(SHOP_NOT_EXIST, SHOP_NOT_EXIST.getMsg());
            }
            // 创建优惠券实体
            ShopCouponsEntity shopCouponsEntity = new ShopCouponsEntity();

            shopCouponsEntity.setCouponSn(CouponCodeGenerator.generateCouponCode())
                    .setCouponName(shopCouponAddForm.getCouponName())
                    .setCouponType(SHOP_COUPONS)
                    .setUsedToShop(shopId)
                    .setDiscountType(shopCouponAddForm.getDiscountType())
                    .setDiscount(shopCouponAddForm.getDiscount())
                    .setMinAmount(shopCouponAddForm.getMinAmount())
                    .setPerLimit(shopCouponAddForm.getPerLimit())
                    .setTotalCount(shopCouponAddForm.getTotalCount())
                    .setDescription(shopCouponAddForm.getDescription())
                    .setStartTime(shopCouponAddForm.getStartTime())
                    .setEndTime(shopCouponAddForm.getEndTime())
                    .setValidDays(shopCouponAddForm.getValidDays())
                    .setUsedToProductType(shopCouponAddForm.getUsedToProductType());
            // 插入优惠券表
            int insert = shopCouponsMapper.insert(shopCouponsEntity);
            if(insert <= 0){
                return ResponseDTO.error(CREATE_COUPON_FAILED, CREATE_COUPON_FAILED.getMsg());
            }

            return ResponseDTO.success("优惠券创建成功，优惠券id为：" + shopCouponsEntity.getId());
        }

        /*
        * 获取该店铺 已有商品类型(商家端)
        * */
        @Override
        @Transactional(rollbackFor = Exception.class)
        public ResponseDTO<List<ProductTypeVO>> getProductTypesByShop() {
              // 校验用户是否登录
              UserVO user = UserHolder.getUser();
              if(user == null){
                  return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
              }
              // 获取用户的店铺id
              Long shopId = userMapper.getShopId(user.getId());
              // 获取店铺实体
              ShopEntity shopEntity = shopMapper.selectById(shopId);
              if(shopEntity == null){
                  return ResponseDTO.error(SHOP_NOT_EXIST, SHOP_NOT_EXIST.getMsg());
              }

              // 查询该店铺所有已上架商品的类型ID（去重）
              List<Long> usedTypeIds = productMapper.selectList(
                            new LambdaQueryWrapper<ProductEntity>()
                                    .eq(ProductEntity::getShopId, shopId)
                                    .eq(ProductEntity::getStatus, 1)
                                    .eq(ProductEntity::getIsDeleted, 0)
                                    .select(ProductEntity::getTypeId)
                    ).stream()
                    .map(ProductEntity::getTypeId)
                    .distinct()  // 去重
                    .toList();
            if (usedTypeIds.isEmpty()) {
                return ResponseDTO.ok(new ArrayList<>());
            }

            // 查询这些类型及其父类型的完整信息
            List<ProductTypeEntity> usedTypes = productTypeMapper.selectList(
                    new LambdaQueryWrapper<ProductTypeEntity>()
                            .in(ProductTypeEntity::getId, usedTypeIds)
                            .eq(ProductTypeEntity::getStatus, StatusEnum.ENABLE)
                            .eq(ProductTypeEntity::getIsDeleted, 0)
            );
            if (usedTypes.isEmpty()) {
                return ResponseDTO.ok(new ArrayList<>());
            }

            // 收集所有父类型id
            Set<Long> allTypeIds = new HashSet<>(usedTypeIds);
            for (ProductTypeEntity type : usedTypes) {
                Long parentId = type.getParentId();
                while (parentId != null && parentId != 0L) {
                    allTypeIds.add(parentId);
                    // 继续向上查找父类型（支持3级分类）
                    ProductTypeEntity parentType = productTypeMapper.selectById(parentId);
                    if (parentType != null) {
                        parentId = parentType.getParentId();
                    } else {
                        break;
                    }
                }
            }

            // 查询所有相关的类型实体（包括父类型）
            List<ProductTypeEntity> allTypes = productTypeMapper.selectList(
                    new LambdaQueryWrapper<ProductTypeEntity>()
                            .in(ProductTypeEntity::getId, allTypeIds)
                            .eq(ProductTypeEntity::getStatus, StatusEnum.ENABLE)
                            .eq(ProductTypeEntity::getIsDeleted, 0)
                            .orderByAsc(ProductTypeEntity::getId)
            );

            // 构建树形结构
            List<ProductTypeVO> tree = buildTypeTree(allTypes);

            return ResponseDTO.ok(tree);
        }

        // 构建类型的树形结构
        private List<ProductTypeVO> buildTypeTree(List<ProductTypeEntity> typeEntities) {
            if (typeEntities == null || typeEntities.isEmpty()) {
                return new ArrayList<>();
            }

            // 转换为 VO
            Map<Long, ProductTypeVO> voMap = new HashMap<>();
            for (ProductTypeEntity entity : typeEntities) {
                ProductTypeVO vo = new ProductTypeVO();
                vo.setId(String.valueOf(entity.getId()));
                vo.setName(entity.getName());
                vo.setChildren(new ArrayList<>());
                voMap.put(entity.getId(), vo);
            }

            // 构建树形结构
            List<ProductTypeVO> rootNodes = new ArrayList<>();
            for (ProductTypeEntity entity : typeEntities) {
                ProductTypeVO vo = voMap.get(entity.getId());
                if (entity.getParentId() == null || entity.getParentId() == 0L) {
                    // 根节点
                    rootNodes.add(vo);
                } else {
                    // 子节点，找到父节点并添加
                    ProductTypeVO parentVo = voMap.get(entity.getParentId());
                    if (parentVo != null) {
                        parentVo.getChildren().add(vo);
                    } else {
                        // 如果父节点不存在，也作为根节点
                        rootNodes.add(vo);
                    }
                }
            }

            return rootNodes;
        }


        /*
        * 更新优惠券
        * 更新策略：
         * 1. 敏感字段(discountType, minAmount, startTime, endTime, usedToProductType)只能在优惠券失效后修改
         *   validDays 现在是"领取后有效天数"，影响新用户领取后的过期时间
         * 2. 其他字段(couponName, perLimit, description)随时可修改
         * 3. 发行数量(totalCount)只能增加不能减少
        * */
        @Override
        @Transactional(rollbackFor = Exception.class)
        public ResponseDTO<String> updateCouponByShop(ShopCouponUpdateForm shopCouponUpdateForm) {
            // 校验用户是否登录
            UserVO user = UserHolder.getUser();
            if (user == null) {
                return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
            }

            String couponId = shopCouponUpdateForm.getId();

            // 查询优惠券是否存在
            ShopCouponsEntity existingCoupon = shopCouponsMapper.selectById(couponId);
            if (existingCoupon == null) {
                return ResponseDTO.error(COUPON_NOT_EXIST,COUPON_NOT_EXIST.getMsg());
            }

            // 校验是否为该店铺的优惠券
            Long shopId = userMapper.getShopId(user.getId());
            if (!existingCoupon.getUsedToShop().equals(shopId)) {
                return ResponseDTO.error(COUPON_NO_PERMISSION_TO_UPDATE,COUPON_NO_PERMISSION_TO_UPDATE.getMsg());
            }

            // 判断优惠券是否已失效
            LocalDateTime now = LocalDateTime.now();
            boolean isExpired = existingCoupon.getEndTime() != null && now.isAfter(existingCoupon.getEndTime());

            // 1. 校验敏感字段（只能在失效后修改）
            if (!isExpired) {
                // 优惠券仍有效，检查是否尝试修改敏感字段
                if (shopCouponUpdateForm.getDiscountType() != null) {
                    return ResponseDTO.fail("优惠券有效期内，不能修改折扣类型");
                }
                if (shopCouponUpdateForm.getMinAmount() != null) {
                    return ResponseDTO.fail("优惠券有效期内，不能修改最低使用金额");
                }
                if (shopCouponUpdateForm.getStartTime() != null) {
                    return ResponseDTO.fail("优惠券有效期内，不能修改生效时间");
                }
                if (shopCouponUpdateForm.getEndTime() != null) {
                    return ResponseDTO.fail("优惠券有效期内，不能修改失效时间");
                }
                if (shopCouponUpdateForm.getUsedToProductType() != null) {
                    return ResponseDTO.fail("优惠券有效期内，不能修改适用商品类型");
                }
                if (shopCouponUpdateForm.getValidDays() != null) {
                    return ResponseDTO.fail("优惠券有效期内，不能修改领取后有效天数");
                }
            }

            // 2. 校验发行数量（只能增加不能减少）
            if (shopCouponUpdateForm.getAddCount() != null) {
                Long addCount = shopCouponUpdateForm.getAddCount();
                if (addCount <= 0) {
                    return ResponseDTO.fail("优惠券发行增加数量必须为正数");
                }
            }

            // 3. 构建更新实体
            ShopCouponsEntity updateEntity = new ShopCouponsEntity();
            updateEntity.setId(Long.valueOf(couponId));

            // 非敏感字段（随时可修改）
            if (shopCouponUpdateForm.getCouponName() != null && !shopCouponUpdateForm.getCouponName().isEmpty()) {
                updateEntity.setCouponName(shopCouponUpdateForm.getCouponName());
            }
            if (shopCouponUpdateForm.getPerLimit() != null) {
                updateEntity.setPerLimit(shopCouponUpdateForm.getPerLimit());
            }
            if (shopCouponUpdateForm.getDescription() != null && !shopCouponUpdateForm.getDescription().isEmpty()) {
                updateEntity.setDescription(shopCouponUpdateForm.getDescription());
            }

            // 敏感字段（只有失效后才能修改）
            if (isExpired) {
                if (shopCouponUpdateForm.getDiscountType() != null) {
                    updateEntity.setDiscountType(shopCouponUpdateForm.getDiscountType());
                }
                if (shopCouponUpdateForm.getDiscount() != null) {
                    updateEntity.setDiscount(shopCouponUpdateForm.getDiscount());
                }
                if (shopCouponUpdateForm.getMinAmount() != null) {
                    updateEntity.setMinAmount(shopCouponUpdateForm.getMinAmount());
                }
                if (shopCouponUpdateForm.getStartTime() != null) {
                    updateEntity.setStartTime(shopCouponUpdateForm.getStartTime());
                }
                if (shopCouponUpdateForm.getEndTime() != null) {
                    updateEntity.setEndTime(shopCouponUpdateForm.getEndTime());
                }
                if (shopCouponUpdateForm.getUsedToProductType() != null) {
                    updateEntity.setUsedToProductType(shopCouponUpdateForm.getUsedToProductType());
                }
                if (shopCouponUpdateForm.getValidDays() != null) {
                    if (shopCouponUpdateForm.getValidDays() <= 0) {
                        return ResponseDTO.fail("领取后有效天数必须大于0");
                    }
                    updateEntity.setValidDays(shopCouponUpdateForm.getValidDays());
                }
            }

            // 发行增加数量（累加到原有总数）
            if (shopCouponUpdateForm.getAddCount() != null) {
                Long newTotalCount = existingCoupon.getTotalCount() + shopCouponUpdateForm.getAddCount();
                updateEntity.setTotalCount(newTotalCount);
            }

            // 执行更新
            int rows = shopCouponsMapper.updateById(updateEntity);
            if (rows <= 0) {
                return ResponseDTO.error(COUPON_UPDATE_FAILED,COUPON_UPDATE_FAILED.getMsg());
            }

            return ResponseDTO.success("优惠券更新成功");
        }


        /*
        * 启用/禁用 优惠券
        * */
        @Override
        @Transactional(rollbackFor = Exception.class)
        public ResponseDTO<String> updateCouponStatus(String couponId, Integer status){
            // 校验用户是否登录
            UserVO user = UserHolder.getUser();
            if(user == null){
                return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
            }

            // 校验参数是否为空
            if (couponId == null || couponId.isEmpty()) {
                return ResponseDTO.fail("优惠券ID不能为空");
            }
            if (status == null || (status != 0 && status != 1)) {
                return ResponseDTO.fail("状态参数错误：0-禁用，1-启用");
            }

            // 查询优惠券是否存在
            ShopCouponsEntity existingCoupon = shopCouponsMapper.selectById(couponId);
            if (existingCoupon == null) {
                return ResponseDTO.error(COUPON_NOT_EXIST, COUPON_NOT_EXIST.getMsg());
            }

            // 校验是否为该店铺的优惠券
            Long shopId = userMapper.getShopId(user.getId());
            if (!existingCoupon.getUsedToShop().equals(shopId)) {
                return ResponseDTO.error(COUPON_NO_PERMISSION_TO_UPDATE, COUPON_NO_PERMISSION_TO_UPDATE.getMsg());
            }

            // 判断当前状态是否与目标状态相同
            StatusEnum currentStatus = existingCoupon.getStatus();
            StatusEnum targetStatus = status == 1 ? StatusEnum.ENABLE : StatusEnum.DISABLE;

            if (currentStatus == targetStatus) {
                String statusDesc = status == 1 ? "启用" : "禁用";
                return ResponseDTO.fail("优惠券已经是" + statusDesc + "状态，无需重复操作");
            }

            // 如果是要启用优惠券，需要校验时间
            if (status == 1) {
                LocalDateTime now = LocalDateTime.now();

                // 检查是否已过有效期
                if (existingCoupon.getEndTime() != null && now.isAfter(existingCoupon.getEndTime())) {
                    return ResponseDTO.error(COUPON_EXPIRED,"优惠券已过期，无法启用");
                }

                // 检查是否未到生效时间
                if (existingCoupon.getStartTime() != null && now.isBefore(existingCoupon.getStartTime())) {
                    return ResponseDTO.error(COUPON_NOT_YET_EFFECTIVE,"优惠券未到生效时间，无法启用");
                }

                // 检查库存是否充足
                if (existingCoupon.getTotalCount() != null && existingCoupon.getReceiveCount() >= existingCoupon.getTotalCount()) {
                    return ResponseDTO.error(COUPON_NOT_ENOUGH_COUNT,"优惠券已领完，无法启用");
                }
            }
            // 如果是要禁用优惠券，需要校验禁用条件
            else {
                LocalDateTime now = LocalDateTime.now();
                Long usedCount = existingCoupon.getUsedCount() != null ? existingCoupon.getUsedCount() : 0L;
                Long receiveCount = existingCoupon.getReceiveCount() != null ? existingCoupon.getReceiveCount() : 0L;

                // 判断是否满足禁用条件
                boolean isAllUsed = usedCount.equals(receiveCount); // 已使用数量等于领取数量
                boolean isExpired = existingCoupon.getEndTime() != null && now.isAfter(existingCoupon.getEndTime()); // 已过期

                if (!isAllUsed && !isExpired) {
                    return ResponseDTO.fail("优惠券不满足禁用条件：只有已使用完（已使用数量=领取数量）或已过期的优惠券才能禁用");
                }
            }

            // 构建更新实体
            ShopCouponsEntity updateEntity = new ShopCouponsEntity();
            updateEntity.setId(Long.valueOf(couponId));
            updateEntity.setStatus(targetStatus);

            // 执行更新
            int rows = shopCouponsMapper.updateById(updateEntity);
            if (rows <= 0) {
                return ResponseDTO.error(COUPON_STATUS_UPDATE_FAILED, COUPON_STATUS_UPDATE_FAILED.getMsg());
            }

            String statusDesc = status == 1 ? "启用" : "禁用";
            return ResponseDTO.success("优惠券" + statusDesc + "成功");
        }


        /*
        * 获取该店铺优惠券列表(商家端)
        * */
        @Override
        @Transactional(rollbackFor = Exception.class)
        public ResponseDTO<PageResult<ShopCouponVO>> getCouponListByShop(ShopCouponForm shopCouponForm) {
              // 校验用户是否登录
            UserVO user = UserHolder.getUser();
            if(user == null){

                return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
            }

            // 获取用户店铺id
            Long shopId = userMapper.getShopId(user.getId());
            if(shopId == null){
                return ResponseDTO.error(SHOP_NOT_EXIST, SHOP_NOT_EXIST.getMsg());
            }

            Page<ShopCouponVO> page = new Page<>(shopCouponForm.getPageNum(), shopCouponForm.getPageSize());
            IPage<ShopCouponVO> resultPage = shopCouponsMapper.getCouponListByShop(page,shopCouponForm,shopId);

            if (resultPage == null) {
                return ResponseDTO.ok(
                        convert2PageResult(new Page<>(shopCouponForm.getPageNum(), shopCouponForm.getPageSize()), null));
            }

            PageResult<ShopCouponVO> pageResult = PageResult.of(
                    resultPage.getCurrent(),
                    resultPage.getSize(),
                    resultPage.getTotal(),
                    resultPage.getPages(),
                    resultPage.getRecords());

            return ResponseDTO.ok(pageResult);

        }

     /*
     * 删除优惠券(商家端)
     * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> deleteCouponByShop(String couponId) {
         // 校验用户是否登录
            UserVO user = UserHolder.getUser();
            if(user == null){
                return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
            }

        // 查询优惠券是否存在
        ShopCouponsEntity existingCoupon = shopCouponsMapper.selectById(couponId);
        if (existingCoupon == null) {
            return ResponseDTO.error(COUPON_NOT_EXIST, COUPON_NOT_EXIST.getMsg());
        }

        // 校验是否为该店铺的优惠券
        Long shopId = userMapper.getShopId(user.getId());
        if (!existingCoupon.getUsedToShop().equals(shopId)) {
            return ResponseDTO.error(COUPON_NO_PERMISSION_TO_DELETE, COUPON_NO_PERMISSION_TO_DELETE.getMsg());
        }

        // 校验优惠券是否已被删除
        if (existingCoupon.getIsDeleted() != null && existingCoupon.getIsDeleted() == 1) {
            return ResponseDTO.fail("优惠券已被删除，无需重复操作");
        }

        // 校验优惠券是否在禁用状态
        if (existingCoupon.getStatus() != StatusEnum.DISABLE) {
            return ResponseDTO.fail("只有禁用状态的优惠券才能删除，请先禁用该优惠券");
        }

        // 执行软删除
        int rows = shopCouponsMapper.deleteByCouponId(couponId);
        if (rows <= 0) {
            return ResponseDTO.error(COUPON_DELETE_FAILED, COUPON_DELETE_FAILED.getMsg());
        }

        return ResponseDTO.success("优惠券删除成功");
    }


}
