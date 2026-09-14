package com.petlife.life.back.module.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.life.back.module.shop.domain.entity.ShopFreezeTimeEntity;
import com.petlife.life.back.module.shop.domain.form.ShopFreezeForm;
import com.petlife.life.back.module.shop.domain.form.ShopListForm;
import com.petlife.life.back.module.shop.domain.vo.ShopListVO;
import com.petlife.life.back.module.shop.mapper.ShopFreezeTimeMapper;
import com.petlife.life.back.module.shop.mapper.ShopManageMapper;
import com.petlife.life.back.module.shop.service.IShopManageService;
import com.petlife.life.front.module.shop.module_product.domain.entity.ProductEntity;
import com.petlife.life.front.module.shop.module_product.domain.entity.ShopEntity;
import com.petlife.life.front.module.shop.module_product.mapper.ProductMapper;
import com.petlife.life.front.module.shop.module_product.mapper.ShopMapper;
import com.petlife.life.front.module.shop.module_product.mapper.SkuMapper;
import com.petlife.life.front.module.user.domain.vo.UserVO;
import com.petlife.life.front.module.user.mapper.UserMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import static com.petlife.base.common.code.ShopErrorCode.*;
import static com.petlife.base.common.code.UserErrorCode.LOGIN_STATE_INVALID;
import static com.petlife.base.common.util.PageUtil.convert2PageResult;
import static com.petlife.life.front.module.shop.module_product.enums.ShopStatusEnum.FROZE;
import static com.petlife.life.front.module.shop.module_product.enums.ShopStatusEnum.OPEN;

/**
 * <p>
 * ShopManageServiceImpl
 * </p>
 *
 * @author han
 * @Date 2026/3/21 09:22
 */
@Service
@Slf4j
public class ShopManageServiceImpl implements IShopManageService {

    @Resource
    private ShopManageMapper shopManageMapper;
    @Resource
    private ShopMapper shopMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private ShopFreezeTimeMapper shopFreezeTimeMapper;
    @Resource
    private ProductMapper productMapper;
    @Resource
    private SkuMapper skuMapper;

    /*
    * 分页查询商铺列表
    * */
    @Override
    public ResponseDTO<PageResult<ShopListVO>> getPageShopList(ShopListForm shopListForm) {
        //校验用户是否登录
        UserVO userVO = UserHolder.getUser();
        if(userVO == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        //查询商铺列表
        Page<ShopListVO> page = new Page<>(shopListForm.getCurrent(),shopListForm.getPageSize());
        IPage<ShopListVO> resultPage = shopManageMapper.getListShop(page,shopListForm);
        if(resultPage == null){
            return ResponseDTO.ok(
                    convert2PageResult(new Page<>(shopListForm.getCurrent(),shopListForm.getPageSize()), null));
        }
        PageResult<ShopListVO> pageResult = PageResult.of(
                shopListForm.getCurrent(),
                shopListForm.getPageSize(),
                resultPage.getTotal(),
                resultPage.getPages(),
                resultPage.getRecords());

        return ResponseDTO.ok(pageResult);
    }

    /*
    * 冻结商铺  TODO 消息通知服务
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> freezeShop(ShopFreezeForm shopFreezeForm) {
        try {
            // 校验用户是否登录
            UserVO userVO = UserHolder.getUser();
            if (userVO == null) {
                return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
            }
            // 获取管理员的名字
            String operatorName = userMapper.getRealNameById(userVO.getId());

            // 校验商铺是否存在
            ShopEntity shopEntity = shopMapper.selectById(shopFreezeForm.getShopId());
            if (shopEntity == null) {
                return ResponseDTO.error(SHOP_NOT_EXIST, SHOP_NOT_EXIST.getMsg());
            }

            // 检查商铺当前状态
            if (shopEntity.getStatus().getValue() == 3) {
                return ResponseDTO.fail("商铺已被冻结");
            }

            if (shopEntity.getStatus().getValue() == 4) {
                return ResponseDTO.fail("商铺已注销，无法冻结");
            }

            // 验证冻结时间配置
            if (shopFreezeForm.getFreezeTimeType() == ShopFreezeForm.FreezeTimeType.CUSTOM) {
                if (shopFreezeForm.getCustomFreezeDays() == null || shopFreezeForm.getCustomFreezeDays() <= 0) {
                    return ResponseDTO.error(SHOP_FREEZE_DAYS_ERROR, SHOP_FREEZE_DAYS_ERROR.getMsg());
                }
            }

            // 更新商铺状态为冻结
            int result = shopManageMapper.updateShopStatus(Long.valueOf(shopFreezeForm.getShopId()), FROZE.getValue());
            if (result <= 0) {
                return ResponseDTO.error(SHOP_FREEZE_FAILED,SHOP_FREEZE_FAILED.getMsg());
            }

            // 创建冻结时间记录
            ShopFreezeTimeEntity freezeTime = new ShopFreezeTimeEntity();
            freezeTime.setShopId(Long.valueOf(shopFreezeForm.getShopId()))
                      .setFreezeStartTime(LocalDateTime.now())
                      .setFreezeType(shopFreezeForm.getFreezeTimeType())
                      .setFreezeDays(shopFreezeForm.getCustomFreezeDays())
                      .setFreezeReason(shopFreezeForm.getFreezeReason())
                      .setOperatorId(userVO.getId())
                      .setOperatorName(operatorName)
                      .setCreateTime(LocalDateTime.now())
                      .setUpdateTime(LocalDateTime.now());

            // 计算冻结结束时间
            freezeTime.setFreezeEndTime(freezeTime.calculateFreezeEndTime());
            // 保存冻结记录
            int freezeResult = shopFreezeTimeMapper.insert(freezeTime);
            if(freezeResult <= 0) {
                return ResponseDTO.error(SHOP_FREEZE_INSERT_FAILED,SHOP_FREEZE_INSERT_FAILED.getMsg());
            }
            // 记录操作日志
            log.info("管理员{}冻结商铺{}，冻结类型：{}，冻结原因：{}",
                    userVO.getId(), shopFreezeForm.getShopId(),
                    shopFreezeForm.getFreezeTimeType().getDesc(),
                    shopFreezeForm.getFreezeReason());

            return ResponseDTO.ok("商铺冻结成功","success");
        }catch (Exception e) {
            log.error("冻结商铺失败，商铺ID：{}", shopFreezeForm.getShopId(), e);
            return ResponseDTO.fail("系统异常，冻结商铺失败");
        }
    }

    /*
    * 解冻商铺冻结   TODO 消息通知服务
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> unfreezeShop(String shopId) {
        try {
            // 校验用户是否登录
            UserVO userVO = UserHolder.getUser();
            if(userVO == null){
                return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
            }

            // 校验商铺是否存在
            ShopEntity shopEntity = shopMapper.selectById(shopId);
            if(shopEntity == null){
                return ResponseDTO.error(SHOP_NOT_EXIST,SHOP_NOT_EXIST.getMsg());
            }

            // 检查商铺当前状态
            if(shopEntity.getStatus() != FROZE) {
                return ResponseDTO.fail("商铺未被冻结，无需解冻");
            }

            // 更新商铺状态为正常营业
            int result = shopManageMapper.updateShopStatus(Long.valueOf(shopId),OPEN.getValue());
            if(result <= 0) {
                return ResponseDTO.error(SHOP_UNFREEZE_FAILED,SHOP_UNFREEZE_FAILED.getMsg());
            }

            // 更新冻结记录为已解冻
            int freezeResult = shopFreezeTimeMapper.markAsUnfrozen(Long.valueOf(shopId));
            if(freezeResult <= 0) {
                return ResponseDTO.error(SHOP_UNFREEZE_INSERT_FAILED,SHOP_UNFREEZE_INSERT_FAILED.getMsg());
            }

            // 记录操作日志
            log.info("管理员{}解冻商铺{}，商铺名称：{}", userVO.getId(), shopId, shopEntity.getShopName());

            return ResponseDTO.ok("商铺解冻成功");

        } catch (Exception e) {
            log.error("解冻商铺失败，商铺ID：{}", shopId, e);
            return ResponseDTO.fail("系统异常，解冻商铺失败");
        }
    }

    /*
    *  检查商铺冻结状态
    * */
    @Override
    public ResponseDTO<Boolean> checkFreezeShop(String shopId) {
        try {
            // 校验用户是否登录
            UserVO userVO = UserHolder.getUser();
            if (userVO == null) {
                return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
            }
            // 校验商铺是否存在
            ShopEntity shopEntity = shopMapper.selectById(shopId);
            if (shopEntity == null) {
                return ResponseDTO.error(SHOP_NOT_EXIST, SHOP_NOT_EXIST.getMsg());
            }
            // 查询最新的冻结记录
            ShopFreezeTimeEntity freezeRecord = shopFreezeTimeMapper.getLatestFreezeRecord(Long.valueOf(shopId));
            if (freezeRecord == null) {
                return ResponseDTO.ok("没有冻结记录",false); //没有冻结记录
            }

            // 检查是否在冻结期内
            boolean isFrozen = freezeRecord.isInFreezePeriod();
            return ResponseDTO.ok(isFrozen);

        } catch (Exception e) {
            log.error("检查商铺冻结状态失败，商铺ID：{}", shopId, e);
            return ResponseDTO.fail("系统异常，检查冻结状态失败");
        }
    }

    /*
    * 自动解冻到期的商铺 每天凌晨2点执行
    * */
    @Scheduled(cron = "0 0 2 * * ?")
    @Transactional
    public void autoUnfreezeExpiredShops(){
        try {
            log.info("开始执行自动解冻任务...");

            // 查询所有已过期的冻结记录
            List<ShopFreezeTimeEntity> expiredFreezes = shopFreezeTimeMapper.getExpiredFreezeRecords();

            if (expiredFreezes.isEmpty()) {
                log.info("没有需要解冻的商铺");
                return;
            }

            int successCount = 0;
            int failCount = 0;

            for (ShopFreezeTimeEntity freezeRecord : expiredFreezes) {
                try {
                    // 更新商铺状态为正常营业
                    int result = shopManageMapper.updateShopStatus(freezeRecord.getShopId(), 1);
                    if (result > 0) {
                        // 标记冻结记录为已解冻
                        // TODO  消息通知服务
                        shopFreezeTimeMapper.markAsUnfrozen(freezeRecord.getShopId());
                        successCount++;
                        log.info("自动解冻商铺成功，商铺ID：{}", freezeRecord.getShopId());
                    } else {
                        failCount++;
                        log.error("自动解冻商铺失败，商铺ID：{}", freezeRecord.getShopId());
                    }
                } catch (Exception e) {
                    failCount++;
                    log.error("自动解冻商铺异常，商铺ID：{}", freezeRecord.getShopId(), e);
                }
            }
            log.info("自动解冻任务完成，成功：{}，失败：{}", successCount, failCount);
        } catch (Exception e) {
            log.error("自动解冻任务执行失败", e);
        }
    }


    /*
    * 注销商铺(同时也删除商铺)
    * */
    @Override
    @Transactional
    public ResponseDTO<String> cancelShop(String shopId) {
        //校验用户是否登录
        UserVO userVO = UserHolder.getUser();
        if(userVO == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        //校验商铺是否存在
        ShopEntity shopEntity = shopMapper.selectById(shopId);
        if(shopEntity == null){
            return ResponseDTO.error(SHOP_NOT_EXIST,SHOP_NOT_EXIST.getMsg());
        }
        try {
            //获取该商铺下的所有商品ID
            List<Long> productIds = productMapper.selectList(
                    new LambdaQueryWrapper<ProductEntity>()
                            .eq(ProductEntity::getShopId, shopId)
                            .select(ProductEntity::getId)
            ).stream().map(ProductEntity::getId).collect(Collectors.toList());

            //如果有商品，则先删除这些商品的SKU
            if (!productIds.isEmpty()) {
                // 删除商品对应的SKU（软删除）
                int skuDeleted = skuMapper.updateBatchByProductIds(productIds);
                log.info("删除了 {} 个SKU记录", skuDeleted);

                // 删除商品（软删除）
                int productDeleted = productMapper.updateBatchByIds(productIds);
                log.info("删除了 {} 个商品记录", productDeleted);
            }

            // 最后注销商铺
            int isDeleted = shopMapper.deleteByShopId(Long.valueOf(shopId));
            if(isDeleted == 0){
                return ResponseDTO.error(SHOP_DELETE_FAILED,SHOP_DELETE_FAILED.getMsg());
            }

            //站内消息通知 TODO

            return ResponseDTO.ok("商铺注销成功");
        } catch (Exception e) {
            log.error("注销商铺失败，商铺ID：{}", shopId, e);
            throw new RuntimeException("注销商铺失败", e);
        }
    }

    /*
    * 查询商铺详情
    * */
    @Override
    public ResponseDTO<ShopListVO> getDetailShopById(String shopId) {
        // 校验用户是否登录
        UserVO userVO = UserHolder.getUser();
        if(userVO == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        // 校验商铺是否存在
        ShopEntity shopEntity = shopMapper.selectById(shopId);
        if(shopEntity == null){
            return ResponseDTO.error(SHOP_NOT_EXIST,SHOP_NOT_EXIST.getMsg());
        }
         String id = String.valueOf(shopEntity.getId());
        // 查询商品详情
        ShopListVO shopListVO = new ShopListVO();
        BeanUtils.copyProperties(shopEntity,shopListVO);
        shopListVO.setId(id);

        return ResponseDTO.ok(shopListVO);
    }
}