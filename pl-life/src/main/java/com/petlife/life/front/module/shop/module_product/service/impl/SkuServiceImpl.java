package com.petlife.life.front.module.shop.module_product.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.life.back.module.shop.domain.entity.SkuAuditEntity;
import com.petlife.life.back.module.shop.enums.AuditResultEnum;
import com.petlife.life.back.module.shop.mapper.SkuAuditMapper;
import com.petlife.life.front.module.shop.module_product.domain.entity.ProductEntity;
import com.petlife.life.front.module.shop.module_product.domain.entity.ShopEntity;
import com.petlife.life.front.module.shop.module_product.domain.entity.SkuEntity;
import com.petlife.life.front.module.shop.module_product.domain.form.SkuAddForm;
import com.petlife.life.front.module.shop.module_product.domain.form.SkuUpdateForm;
import com.petlife.life.front.module.shop.module_product.domain.vo.ShopSkuListVO;
import com.petlife.life.front.module.shop.module_product.domain.vo.ShopSkuVO;
import com.petlife.life.front.module.shop.module_product.enums.SkuStatusEnum;
import com.petlife.life.front.module.shop.module_product.mapper.ProductMapper;
import com.petlife.life.front.module.shop.module_product.mapper.ShopMapper;
import com.petlife.life.front.module.shop.module_product.mapper.SkuMapper;
import com.petlife.life.front.module.shop.module_product.service.ISkuService;
import com.petlife.life.front.module.user.domain.vo.UserVO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

import static com.petlife.base.common.code.ShopErrorCode.*;
import static com.petlife.base.common.code.UserErrorCode.*;
import static com.petlife.life.back.module.shop.enums.AuditTypeEnum.ADD_AUDIT;
import static com.petlife.life.back.module.shop.enums.AuditTypeEnum.UPDATE_AUDIT;
import static com.petlife.life.front.module.shop.module_product.enums.SkuStatusEnum.AUDIT;
import static com.petlife.life.front.module.shop.module_product.enums.SkuStatusEnum.REMOVED_FROM_THE_SHELVES;
import static com.petlife.life.front.module.shop.module_product.enums.SkuStatusEnum.SHELVES;
import static java.time.LocalDateTime.now;

/**
 * <p>
 * SkuServiceImpl
 * </p>
 *
 * @author han
 * @since 2025/11/13
 */
@Service
@Slf4j
public class SkuServiceImpl extends ServiceImpl<SkuMapper, SkuEntity> implements ISkuService {

    private final ObjectMapper objectMapper = new ObjectMapper();
    @Resource
    private SkuMapper skuMapper;
    @Resource
    private ProductMapper productMapper;
    @Resource
    private ShopMapper shopMapper;
    @Resource
    private SkuAuditMapper skuAuditMapper;
    /*
     * 获取商铺中商品的sku列表
     * */

    /*
     * 添加sku服务
     * */
    @Override
    @Transactional
    public ResponseDTO<String> addSku(List<SkuAddForm> addFormList, String productId) {
        // 校验用户是否登录
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        //校验addFormList中的sku编码是否重复
        List<String> skuSnList = addFormList.stream().map(SkuAddForm::getSkuSn).toList();
        if (skuSnList.size() != new HashSet<>(skuSnList).size()) {
            return ResponseDTO.error(SKU_SN_REPEAT, SKU_SN_REPEAT.getMsg());
        }
        //校验商品是否存在
        ProductEntity productEntity = productMapper.selectById(productId);
        if (productEntity == null) {
            return ResponseDTO.error(PRODUCT_NOT_EXIST, PRODUCT_NOT_EXIST.getMsg());
        }
        //向sku表插入数据
        for (SkuAddForm sku : addFormList) {
            //校验sku编码是否与已有的编码重复
            int count = skuMapper.isSkuSnExistsInProduct(sku.getSkuSn(), Long.valueOf(productId));
            if (count > 0) {
                return ResponseDTO.error(SKU_SN_REPEAT, SKU_SN_REPEAT.getMsg());
            }
            SkuEntity skuEntity = new SkuEntity();
            BeanUtil.copyProperties(sku, skuEntity, "specJson");
            Map<String, Object> specJsonMap = sku.getSpecJson();
            String specText = convertSpecJsonToText(specJsonMap);
            //将Map转换为JSON字符串
            String specJsonStr;
            try {
                specJsonStr = objectMapper.writeValueAsString(specJsonMap);
            } catch (Exception e) {
                //log.error("转换specJson为JSON字符串失败: {}", e.getMessage(), e);
                return ResponseDTO.error(SKU_ADD_FAILED, "规格数据格式错误");
            }
            skuEntity.setProductId(Long.valueOf(productId))
                     .setSpecJson(specJsonStr)
                     .setSpecText(specText)
                     .setStatus(AUDIT);
            int insertSku = skuMapper.insert(skuEntity);
            if (insertSku == 0) {
                return ResponseDTO.error(SKU_ADD_FAILED, SKU_ADD_FAILED.getMsg());
            }
            //插入审核记录
            SkuAuditEntity skuAuditEntity = new SkuAuditEntity();
            BeanUtil.copyProperties(skuEntity, skuAuditEntity);
            skuAuditEntity.setProductId(Long.valueOf(productId))
                          .setSkuId(skuEntity.getSkuId())
                          .setAuditType(ADD_AUDIT)
                          .setAuditResult(AuditResultEnum.UNDER_REVIEW);
            int insertAudit = skuAuditMapper.insert(skuAuditEntity);
            if (insertAudit == 0) {
                return ResponseDTO.error(SKU_ADD_FAILED, SKU_ADD_FAILED.getMsg());
            }
        }
        return ResponseDTO.ok("sku添加申请发送成功，请等待审核");
    }

    /*
     * specJson 转为 specText
     * */
    private String convertSpecJsonToText(Map<String, Object> specJson) {
        try {
            StringBuilder specTextBuilder = new StringBuilder();
            int i = 0;
            for (Map.Entry<String, Object> entry : specJson.entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();
                // 格式化为 "颜色：红色"
                specTextBuilder.append(key).append(":").append(value.toString());
                // 不是最后一个规格时添加分隔符
                if (i < specJson.size() - 1) {
                    specTextBuilder.append(" | ");
                }
                i++;
            }
            return specTextBuilder.toString();
        } catch (Exception e) {
            // 解析失败时返回空字符串或日志记录
            //log.error("转换specJson失败: {}", e.getMessage(), e);
            return "";
        }
    }


    /*
     * 更新商品sku信息服务
     * */
    @Override
    @Transactional
    public ResponseDTO<String> updateSku(List<SkuUpdateForm> updateFormList, String productId) {
        // 校验用户是否登录
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        //校验商品是否存在
        ProductEntity productEntity = productMapper.selectById(productId);
        if (productEntity == null) {
            return ResponseDTO.error(PRODUCT_NOT_EXIST, PRODUCT_NOT_EXIST.getMsg());
        }
        //更新sku列表
        for (SkuUpdateForm skuUpdateForm : updateFormList) {
            //校验sku编码是否与已有的编码重复
            int count = skuMapper.isSkuSnExistsInProduct(skuUpdateForm.getSkuSn(), Long.valueOf(productId));
            if (count > 0) {
                return ResponseDTO.error(SKU_SN_REPEAT, SKU_SN_REPEAT.getMsg());
            }
            //校验sku状态
            SkuEntity skuEntity = skuMapper.selectById(skuUpdateForm.getSkuId());
            if (skuEntity == null) {
                return ResponseDTO.error(SKU_NOT_FOUND, SKU_NOT_FOUND.getMsg());
            }
            if (skuEntity.getStatus() != REMOVED_FROM_THE_SHELVES) {
                return ResponseDTO.error(SKU_ERROR_STATUS, SKU_ERROR_STATUS.getMsg());
            }
            //查询该sku是否已有待审核的更新记录
            LambdaQueryWrapper<SkuAuditEntity> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(SkuAuditEntity::getSkuId, skuUpdateForm.getSkuId())
                        .eq(SkuAuditEntity::getAuditResult, AuditResultEnum.UNDER_REVIEW)
                        .eq(SkuAuditEntity::getAuditType, UPDATE_AUDIT);
            SkuAuditEntity skuAuditEntityAno = skuAuditMapper.selectOne(queryWrapper);
            if (skuAuditEntityAno != null) {
                return ResponseDTO.error(USER_HAS_SKU_UPDATE_APPLY,"已有待审核的更新记录，无法再次提交更新");
            }
            //插入更新记录
            SkuAuditEntity skuAuditEntity = new SkuAuditEntity();
            BeanUtil.copyProperties(skuUpdateForm, skuAuditEntity);
            skuAuditEntity.setProductId(Long.valueOf(productId))
                          .setSkuId(Long.valueOf(skuUpdateForm.getSkuId()))
                          .setAuditType(UPDATE_AUDIT)
                          .setAuditResult(AuditResultEnum.UNDER_REVIEW);
            if(skuUpdateForm.getSpecJson() != null){
                String specText = convertSpecJsonToText(skuUpdateForm.getSpecJson());
                skuAuditEntity.setSpecText(specText);
            }
            int isInsert = skuAuditMapper.insert(skuAuditEntity);
            if (isInsert == 0) {
                return ResponseDTO.error(SKU_UPDATE_FAILED, SKU_UPDATE_FAILED.getMsg());
            }

        }
        return ResponseDTO.ok("sku更新申请发送成功，请等待审核");
    }

    /*
     * 获取商品sku列表服务
     * */
    @Override
    @Transactional
    public ResponseDTO<PageResult<ShopSkuListVO>> getSkuList(String productId, Integer pageNum, Integer pageSize) {
        // 校验用户是否登录
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        //校验参数
        if (productId == null || Long.parseLong(productId) <= 0) {
            return ResponseDTO.fail("商品ID不能为空");
        }
        if (pageNum == null || pageNum <= 0) {
            return ResponseDTO.fail("pageNum参数出错");
        }
        if (pageSize == null || pageSize <= 0) {
            return ResponseDTO.fail("pageSize参数出错");
        }
        //校验商品是否存在
        ProductEntity product = productMapper.selectById(productId);
        if (product == null) {
            return ResponseDTO.fail("商品不存在");
        }
        //校验用户是否有权限查看该商品的SKU（必须是商品所属店铺的商家）
        Long shopId = product.getShopId();
        if (shopId != null) {
            ShopEntity shop = shopMapper.selectById(shopId);
            if (shop != null && !shop.getUserId().equals(userVO.getId())) {
                return ResponseDTO.fail("无权限查看该商品的SKU信息");
            }
        }
        //创建分页对象
        Page<SkuEntity> page = new Page<>(pageNum, pageSize);

        //构建查询条件
        LambdaQueryWrapper<SkuEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SkuEntity::getProductId, productId)
                    .eq(SkuEntity::getIsDeleted, 0)
                    .orderByDesc(SkuEntity::getCreateTime);
        //执行分页查询
        Page<SkuEntity> skuPage = skuMapper.selectPage(page, queryWrapper);
        //转换为VO列表
        List<ShopSkuListVO> skuList = skuPage.getRecords().stream()
                .map(skuEntity -> {
                  ShopSkuListVO vo = new ShopSkuListVO();
                  BeanUtil.copyProperties(skuEntity, vo);
                  //设置销售价格
                    vo.setSellPrice(skuEntity.getPrice())
                  //设置库存状态
                      .setStockStatus(getStockStatus(skuEntity.getStock()));

                  return vo;
                }).collect(Collectors.toList());

             //创建PageResult对象
             PageResult<ShopSkuListVO> pageResult = PageResult.of(
                     skuPage.getCurrent(),
                     skuPage.getSize(),
                     skuPage.getTotal(),
                     skuPage.getPages(),
                     skuList
             );

             return ResponseDTO.ok(pageResult);
    }

    /*
    * 获取库存状态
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
    * 获取sku详情服务
    * */
    @Override
    public ResponseDTO<ShopSkuVO> getSkuDetail(String skuId){
        //校验用户是否登录
        UserVO user = UserHolder.getUser();
        if (user == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        //获取sku实体
        SkuEntity skuEntity = skuMapper.selectById(skuId);
        if (skuEntity == null) {
            return ResponseDTO.error(SKU_NOT_FOUND, SKU_NOT_FOUND.getMsg());
        }
        ShopSkuVO shopSkuVO = new ShopSkuVO();
        BeanUtil.copyProperties(skuEntity, shopSkuVO);
                 shopSkuVO.setStockStatus(getStockStatus(skuEntity.getStock()));
        return ResponseDTO.ok(shopSkuVO);
    }

    /*
    * 上架/下架sku(面向商家)
    * */
    @Override
    @Transactional
    public ResponseDTO<String> updateSkuStatus(String skuId, Integer status) {
        //校验用户是否登录
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        //校验参数
        if (skuId == null || Long.parseLong(skuId) <= 0) {
            return ResponseDTO.fail("SKU ID不能为空");
        }
        if (status == null || (status != 0 && status != 1)) {
            return ResponseDTO.fail("状态参数错误（0-下架，1-上架）");
        }
        //查询SKU信息
        SkuEntity sku = skuMapper.selectById(skuId);
        if (sku == null) {
            return ResponseDTO.error(SKU_NOT_FOUND, SKU_NOT_FOUND.getMsg());
        }
        //校验用户权限
        ProductEntity product = productMapper.selectById(sku.getProductId());
        if (product == null) {
            return ResponseDTO.error(PRODUCT_NOT_EXIST, PRODUCT_NOT_EXIST.getMsg());
        }

        Long shopId = product.getShopId();
        if (shopId != null) {
            ShopEntity shop = shopMapper.selectById(shopId);
            if (shop != null && !shop.getUserId().equals(userVO.getId())) {
                return ResponseDTO.fail("无权限操作该SKU");
            }
        }
        //检查当前状态和目标状态是否相同
        if (sku.getStatus().getValue() == status) {
            return ResponseDTO.fail("SKU已经是目标状态");
        }
        //检查库存（上架时需要检查）
        if (status == 1 && (sku.getStock() == null || sku.getStock() <= 0)) {
            return ResponseDTO.fail("库存不足，无法上架");
        }
        // 更新SKU状态
        SkuStatusEnum targetStatus = status == 1 ? SHELVES : REMOVED_FROM_THE_SHELVES;
        LambdaUpdateWrapper<SkuEntity> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(SkuEntity::getSkuId, skuId)
                     .set(SkuEntity::getStatus, targetStatus)
                     .set(SkuEntity::getUpdateTime, now())
                     .set(SkuEntity::getPublishTime,now());

        int updateCount = skuMapper.update(null, updateWrapper);
        if (updateCount > 0) {
            String action = status == 1 ? SHELVES.getDesc() : REMOVED_FROM_THE_SHELVES.getDesc();
           // log.info("SKU状态更新成功，skuId: {}, 操作: {}", skuId, action);
            return ResponseDTO.ok("200","SKU" + action + "成功");
        } else {
            return ResponseDTO.error(SKU_SHELVES_UPDATE_FAILED, SKU_SHELVES_UPDATE_FAILED.getMsg());
        }

    }

    /*
    * 批量上架/下架sku(面向商家)
    * */
    @Override
    @Transactional
    public ResponseDTO<String> updateSkuStatusBatch(List<String> skuIds, Integer status) {
        //校验用户登录状态
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        //校验参数
        if (CollectionUtils.isEmpty(skuIds)) {
            return ResponseDTO.fail("SKU ID列表不能为空");
        }
        if (status == null || (status != 0 && status != 1)) {
            return ResponseDTO.fail("状态参数错误（0-下架，1-上架）");
        }
        //查询所有SKU信息并验证权限
        List<SkuEntity> skuList = skuMapper.selectBatchIds(skuIds);
        if (CollectionUtils.isEmpty(skuList)) {
            return ResponseDTO.fail("SKU不存在");
        }

        List<Long> validSkuIds = new ArrayList<>();
        List<String> permissionFailedSkus = new ArrayList<>();
        List<String> statusFailedSkus = new ArrayList<>();
        List<String> stockFailedSkus = new ArrayList<>();

        SkuStatusEnum targetStatus = status == 1 ? SHELVES : REMOVED_FROM_THE_SHELVES;
        String action = status == 1 ? SHELVES.getDesc() : REMOVED_FROM_THE_SHELVES.getDesc();

        for (SkuEntity sku : skuList) {
            //校验商品归属和用户权限
            ProductEntity product = productMapper.selectById(sku.getProductId());
            if (product == null) {
                permissionFailedSkus.add(sku.getSkuId() + ": 商品不存在");
                continue;
            }
            //校验用户权限
            Long shopId = product.getShopId();
            if (shopId != null) {
                ShopEntity shop = shopMapper.selectById(shopId);
                if (shop != null && !shop.getUserId().equals(userVO.getId())) {
                    permissionFailedSkus.add(sku.getSkuId() + ": 无权限操作该SKU");
                    continue;
                }
            }
            //检查当前状态和目标状态是否相同
            if (sku.getStatus().getValue() == status) {
                statusFailedSkus.add(sku.getSkuId() + ": SKU已经是" + action + "状态");
                continue;
            }
            //检查库存（上架时需要检查）
            if (status == 1 && (sku.getStock() == null || sku.getStock() <= 0)) {
                stockFailedSkus.add(sku.getSkuId() + ": 库存不足，无法上架");
                continue;
            }
            validSkuIds.add(sku.getSkuId());
        }

        //执行SQL批量更新
        if (!validSkuIds.isEmpty()) {
            LambdaUpdateWrapper<SkuEntity> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.in(SkuEntity::getSkuId, validSkuIds)
                         .eq(SkuEntity::getIsDeleted, 0)
                         .set(SkuEntity::getStatus, targetStatus)
                         .set(SkuEntity::getUpdateTime, now());
            if(targetStatus == SHELVES){
                updateWrapper.set(SkuEntity::getPublishTime,now());
            }
            int successCount = skuMapper.update(null, updateWrapper);

            //构建详细结果报告
            StringBuilder resultMsg = new StringBuilder();
            resultMsg.append("批量").append(action).append("操作完成。");

            if (successCount > 0) {
                resultMsg.append("成功").append(action).append(successCount).append("个SKU。");
            }
            if (!permissionFailedSkus.isEmpty()) {
                resultMsg.append("权限失败").append(permissionFailedSkus.size()).append("个：")
                        .append(String.join("; ", permissionFailedSkus)).append("。");
            }
            if (!statusFailedSkus.isEmpty()) {
                resultMsg.append("状态检查失败").append(statusFailedSkus.size()).append("个：")
                        .append(String.join("; ", statusFailedSkus)).append("。");
            }
            if (!stockFailedSkus.isEmpty()) {
                resultMsg.append("库存检查失败").append(stockFailedSkus.size()).append("个：")
                        .append(String.join("; ", stockFailedSkus)).append("。");
            }
            return ResponseDTO.ok(resultMsg.toString());
        } else {
            return ResponseDTO.fail("没有符合条件的SKU可进行" + action + "操作");
        }
    }

    /*
    * 删除sku服务
    * */
    @Override
    @Transactional
    public ResponseDTO<String> deleteSku(String skuId) {
        //校验用户是否登录
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        //校验参数
        if (skuId == null || Long.parseLong(skuId) <= 0) {
            return ResponseDTO.fail("SKU ID不能为空");
        }
        //查询SKU信息
        SkuEntity sku = skuMapper.selectById(skuId);
        if (sku == null) {
            return ResponseDTO.error(SKU_NOT_FOUND, SKU_NOT_FOUND.getMsg());
        }
        //校验用户权限
        ProductEntity product = productMapper.selectById(sku.getProductId());
        if (product == null) {
            return ResponseDTO.error(PRODUCT_NOT_EXIST, PRODUCT_NOT_EXIST.getMsg());
        }
        Long shopId = product.getShopId();
        if (shopId != null) {
            ShopEntity shop = shopMapper.selectById(shopId);
            if (shop != null && !shop.getUserId().equals(userVO.getId())) {
                return ResponseDTO.fail("无权限删除该SKU");
            }
        }
        //检查SKU是否已上架（上架状态的SKU不能直接删除）
        if (sku.getStatus() == SHELVES) {
            return ResponseDTO.fail("SKU已上架，请先下架后再删除");
        }
        //执行逻辑删除（软删除）
        LambdaUpdateWrapper<SkuEntity> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(SkuEntity::getSkuId, skuId)
                     .set(SkuEntity::getIsDeleted, 1)
                     .set(SkuEntity::getUpdateTime, now());

        int updateCount = skuMapper.update(null, updateWrapper);
        if (updateCount > 0) {
            //log.info("SKU删除成功，skuId: {}", skuId);
            return ResponseDTO.ok("200","SKU删除成功");
        } else {
            return ResponseDTO.error(SKU_DELETE_FAILED, SKU_DELETE_FAILED.getMsg());
           }
        }

    /*
    批量删除sku服务
    * */
    @Override
    @Transactional
    public ResponseDTO<String> deleteSkuBatch(List<String> skuIds) {
        //校验用户登录状态
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        //校验参数
        if (CollectionUtils.isEmpty(skuIds)) {
            return ResponseDTO.fail("SKU ID列表不能为空");
        }
        //查询所有SKU信息并验证权限
        List<SkuEntity> skuList = skuMapper.selectBatchIds(skuIds);
        if (CollectionUtils.isEmpty(skuList)) {
            return ResponseDTO.fail("SKU不存在");
        }

        List<Long> validSkuIds = new ArrayList<>();
        List<String> permissionFailedSkus = new ArrayList<>();
        List<String> statusFailedSkus = new ArrayList<>();

        for (SkuEntity sku : skuList) {
            //校验商品归属和用户权限
            ProductEntity product = productMapper.selectById(sku.getProductId());
            if (product == null) {
                permissionFailedSkus.add(sku.getSkuId() + ": 商品不存在");
                continue;
            }
            //校验用户权限
            Long shopId = product.getShopId();
            if (shopId != null) {
                ShopEntity shop = shopMapper.selectById(shopId);
                if (shop != null && !shop.getUserId().equals(userVO.getId())) {
                    permissionFailedSkus.add(sku.getSkuId() + ": 无权限删除该SKU");
                    continue;
                }
            }
            //检查SKU是否已上架
            if (sku.getStatus() == SHELVES) {
                statusFailedSkus.add(sku.getSkuId() + ": SKU已上架，请先下架后再删除");
                continue;
            }
            validSkuIds.add(sku.getSkuId());
        }

        //执行SQL批量删除
        if (!validSkuIds.isEmpty()) {
            LambdaUpdateWrapper<SkuEntity> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.in(SkuEntity::getSkuId, validSkuIds)
                         .eq(SkuEntity::getIsDeleted, 0)
                         .set(SkuEntity::getIsDeleted, 1)
                         .set(SkuEntity::getUpdateTime, now());

            int successCount = skuMapper.update(null, updateWrapper);
            //构建详细结果报告
            StringBuilder resultMsg = new StringBuilder();
            resultMsg.append("批量删除完成。");

            if (successCount > 0) {
                resultMsg.append("成功删除").append(successCount).append("个SKU。");
            }
            if (!permissionFailedSkus.isEmpty()) {
                resultMsg.append("权限失败").append(permissionFailedSkus.size()).append("个：")
                        .append(String.join("; ", permissionFailedSkus)).append("。");
            }
            //log.info(statusFailedSkus.size()+" ");
            if (!statusFailedSkus.isEmpty()) {
                resultMsg.append("状态检查失败").append(statusFailedSkus.size()).append("个：")
                        .append(String.join("; ", statusFailedSkus)).append("。");
            }
            return ResponseDTO.ok(resultMsg.toString());
        } else {
            return ResponseDTO.fail("没有符合条件的SKU可删除");
        }

    }


}