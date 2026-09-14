package com.petlife.life.front.module.travel.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.base.common.util.CacheClient;
import com.petlife.base.constant.RedisKeyConst;
import com.petlife.base.handler.BusinessException;
import com.petlife.life.front.module.travel.domain.dto.ProductReviewAppendDTO;
import com.petlife.life.front.module.travel.domain.dto.ProductReviewDTO;
import com.petlife.life.front.module.travel.domain.dto.ProductReviewQueryDTO;
import com.petlife.life.front.module.travel.domain.entity.ProductOrderEntity;
import com.petlife.life.front.module.travel.domain.entity.ProductReviewEntity;
import com.petlife.life.front.module.travel.domain.enums.TravelOrderStatus;
import com.petlife.life.front.module.travel.domain.vo.ProductReviewStatsVO;
import com.petlife.life.front.module.travel.domain.vo.ProductReviewVO;
import com.petlife.life.front.module.travel.mapper.ProductOrderMapper;
import com.petlife.life.front.module.travel.mapper.ProductReviewMapper;
import com.petlife.life.front.module.travel.service.ProductReviewIService;
import com.petlife.life.front.module.user.domain.entity.User;
import com.petlife.life.front.module.user.mapper.UserMapper;
import com.petlife.life.front.util.SensitiveWordFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 产品评价服务实现类
 * 提供产品评价的创建、追加、删除、恢复、查询等功能
 *
 * @author PetLife
 * @since 2026-03-26
 */
@Service
@RequiredArgsConstructor
public class ProductReviewIServiceImpl extends ServiceImpl<ProductReviewMapper, ProductReviewEntity> implements ProductReviewIService {

    /** 产品评价 Mapper 接口 */
    private final ProductReviewMapper productReviewMapper;
    
    /** 产品订单 Mapper 接口 */
    private final ProductOrderMapper productOrderMapper;
    
    /** 用户 Mapper 接口 */
    private final UserMapper userMapper;
    
    /** 缓存客户端工具类 */
    private final CacheClient cacheClient;
    
    /** 线程池执行器 */
    private final ThreadPoolTaskExecutor threadPoolTaskExecutor;
    
    /** 违规词过滤器 */
    private final SensitiveWordFilter sensitiveWordFilter;

    /**
     * 创建产品评价
     * 验证订单有效性后，为已完成订单创建主评价，并清除相关缓存
     *
     * @param dto 评价信息传输对象，包含订单 ID、产品 ID、评分、内容、图片等
     * @param userId 当前用户 ID
     * @return 创建成功的评价 VO 对象
     * @throws BusinessException 当订单不存在、不属于当前用户、订单未完成或已评价时抛出
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductReviewVO createReview(ProductReviewDTO dto, Long userId) {
        ProductOrderEntity order = productOrderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("只能评价自己的订单");
        }
        if (order.getStatus() == null || order.getStatus() != TravelOrderStatus.COMPLETED) {
            throw new BusinessException("只能评价已完成的订单");
        }

        ProductReviewEntity existingReview = productReviewMapper.getMainReviewByOrderIdAndUserId(dto.getOrderId(), userId);
        if (existingReview != null && !existingReview.getIsDeleted()) {
            throw new BusinessException("该订单已评价，请使用追加评价功能");
        }

        String content = dto.getContent();
        if (StrUtil.isNotBlank(content)) {
            sensitiveWordFilter.validateAndThrow(content, "评价内容");
        }

        ProductReviewEntity entity = new ProductReviewEntity();
        BeanUtil.copyProperties(dto, entity);
        entity.setUserId(userId);
        entity.setParentId(null);
        entity.setMerchantReply(null);
        entity.setIsDeleted(false);
        save(entity);

        clearReviewCache(entity.getProductId());

        return convertToVO(entity);
    }

    /**
     * 追加评价
     * 基于已有的主评价追加新的评价内容（追加评价不设置评分）
     *
     * @param dto 追加评价传输对象，包含父评价 ID、追加内容、图片等
     * @param userId 当前用户 ID
     * @return 追加成功的评价 VO 对象
     * @throws BusinessException 当父评价不存在、不属于当前用户或已被删除时抛出
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductReviewVO appendReview(ProductReviewAppendDTO dto, Long userId) {
        ProductReviewEntity parentReview = productReviewMapper.selectById(dto.getParentId());
        if (parentReview == null) {
            throw new BusinessException("父评价不存在");
        }
        if (!parentReview.getUserId().equals(userId)) {
            throw new BusinessException("只能追加自己的评价");
        }
        if (parentReview.getIsDeleted()) {
            throw new BusinessException("无法追加已删除的评价");
        }

        String content = dto.getContent();
        if (StrUtil.isNotBlank(content)) {
            sensitiveWordFilter.validateAndThrow(content, "追加评价内容");
        }

        ProductReviewEntity entity = new ProductReviewEntity();
        BeanUtil.copyProperties(dto, entity);
        entity.setUserId(userId);
        entity.setOrderId(parentReview.getOrderId());
        entity.setProductId(parentReview.getProductId());
        entity.setParentId(parentReview.getId());
        entity.setRating(null);
        entity.setMerchantReply(null);
        entity.setIsDeleted(false);
        save(entity);

        clearReviewCache(entity.getProductId());

        return convertToVO(entity);
    }

    /**
     * 删除评价
     * 逻辑删除评价记录（设置 is_deleted 标志），仅删除自己的评价
     *
     * @param reviewId 评价 ID
     * @param userId 当前用户 ID
     * @throws BusinessException 当评价不存在、不属于当前用户或已被删除时抛出
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteReview(Long reviewId, Long userId) {
        ProductReviewEntity review = productReviewMapper.selectById(reviewId);
        if (review == null) {
            throw new BusinessException("评价不存在");
        }
        if (!review.getUserId().equals(userId)) {
            throw new BusinessException("只能删除自己的评价");
        }
        if (review.getIsDeleted()) {
            throw new BusinessException("评价已删除");
        }

        review.setIsDeleted(true);
        updateById(review);

        if (review.getParentId() == null) {
            clearReviewCache(review.getProductId());
        }
    }

    /**
     * 恢复评价
     * 恢复被逻辑删除的评价记录，仅恢复自己的评价
     *
     * @param reviewId 评价 ID
     * @param userId 当前用户 ID
     * @throws BusinessException 当评价不存在、不属于当前用户或未被删除时抛出
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restoreReview(Long reviewId, Long userId) {
        ProductReviewEntity review = productReviewMapper.selectById(reviewId);
        if (review == null) {
            throw new BusinessException("评价不存在");
        }
        if (!review.getUserId().equals(userId)) {
            throw new BusinessException("只能回复自己的评价");
        }
        if (!review.getIsDeleted()) {
            throw new BusinessException("评价未被删除");
        }

        review.setIsDeleted(false);
        updateById(review);

        if (review.getParentId() == null) {
            clearReviewCache(review.getProductId());
        }
    }

    /**
     * 获取评价详情
     * 查询指定评价的详细信息，若为主评价则同时返回其所有追加评价
     *
     * @param reviewId 评价 ID
     * @param userId 当前用户 ID
     * @return 评价详情 VO 对象，包含追加评价列表
     * @throws BusinessException 当评价不存在时抛出
     */
    @Override
    public ProductReviewVO getReviewDetail(Long reviewId, Long userId) {
        ProductReviewEntity review = productReviewMapper.selectById(reviewId);
        if (review == null) {
            throw new BusinessException("评价不存在");
        }

        ProductReviewVO vo = convertToVO(review);

        if (review.getParentId() == null) {
            List<ProductReviewEntity> appendReviews = productReviewMapper.getAppendReviewsByParentId(reviewId);
            List<ProductReviewVO> appendReviewVOs = appendReviews.stream()
                    .map(this::convertToVO)
                    .collect(Collectors.toList());
            vo.setAppendReviews(appendReviewVOs);
        }

        return vo;
    }

    /**
     * 分页查询产品评价
     * 支持按产品 ID、评分等条件筛选，优先从 Redis 缓存中获取数据
     *
     * @param queryDTO 评价查询条件传输对象
     * @return 分页后的评价 VO 列表
     * @throws BusinessException 当产品 ID 为空时抛出
     */
    @Override
    public IPage<ProductReviewVO> pageReviews(ProductReviewQueryDTO queryDTO) {
        if (queryDTO.getProductId() == null) {
            throw new BusinessException("产品ID不能为空");
        }

        String cacheKey = RedisKeyConst.PRODUCT_REVIEW_KEY + queryDTO.getProductId() + ":" + queryDTO.getCurrent() + ":" + queryDTO.getPageSize();

//        Page<ProductReviewVO> cachedResult = cacheClient.queryWithPage(
//                cacheKey,
//                ProductReviewVO.class,
//                id -> loadReviewsFromDB(queryDTO),
//                RedisKeyConst.PRODUCT_REVIEW_TTL,
//                java.util.concurrent.TimeUnit.MINUTES
//        );

//        if (cachedResult != null) {
//            Page<ProductReviewVO> page = new Page<>(queryDTO.getCurrent(), queryDTO.getPageSize(), cachedResult.getTotal());
//            page.setRecords(cachedResult.getRecords());
//            return page;
//        }

        return loadReviewsFromDB(queryDTO);
    }

    /**
     * 获取产品评价统计信息
     * 统计产品的总评价数、平均评分及各星级评价数量，使用 Redis 缓存优化查询性能
     *
     * @param productId 产品 ID
     * @return 评价统计 VO 对象，包含总数、平均分、各星级数量等
     */
    @Override
    public ProductReviewStatsVO getReviewStats(Long productId) {
        //String cacheKey = RedisKeyConst.PRODUCT_REVIEW_STATS_KEY + productId;

        ProductReviewStatsVO cachedStats = cacheClient.queryWithPassThrough(
                RedisKeyConst.PRODUCT_REVIEW_STATS_KEY,
                productId,
                ProductReviewStatsVO.class,
                id -> loadReviewStatsFromDB(productId),
                RedisKeyConst.PRODUCT_REVIEW_TTL,
                java.util.concurrent.TimeUnit.MINUTES
        );

        return cachedStats;
    }

    /**
     * 分页查询我的评价
     * 查询当前用户的所有评价记录，支持按删除状态筛选
     *
     * @param userId 用户 ID
     * @param status 评价状态（0-未删除，1-已删除）
     * @param current 当前页码
     * @param size 每页大小
     * @return 分页后的评价 VO 列表
     */
    @Override
    public IPage<ProductReviewVO> pageMyReviews(Long userId, Integer status, long current, long size) {
        LambdaQueryWrapper<ProductReviewEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ProductReviewEntity::getUserId, userId)
                .eq(status != null, ProductReviewEntity::getIsDeleted, status == 1)
                .orderByDesc(ProductReviewEntity::getCreateTime);

        Page<ProductReviewEntity> page = new Page<>(current, size);
        IPage<ProductReviewEntity> entityPage = page(page, queryWrapper);

        Page<ProductReviewVO> voPage = new Page<>(entityPage.getCurrent(), entityPage.getSize(), entityPage.getTotal());
        List<ProductReviewVO> voList = entityPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    /**
     * 从数据库加载评价列表
     * 支持查询主评价或包含追加评价的完整列表
     *
     * @param queryDTO 评价查询条件
     * @return 分页后的评价 VO 列表
     */
    private Page<ProductReviewVO> loadReviewsFromDB(ProductReviewQueryDTO queryDTO) {
        int offset = (int) ((queryDTO.getCurrent() - 1) * queryDTO.getPageSize());
        int limit = queryDTO.getPageSize().intValue();

        List<ProductReviewEntity> mainReviews;
        LambdaQueryWrapper<ProductReviewEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ProductReviewEntity::getProductId, queryDTO.getProductId())
                .orderByDesc(ProductReviewEntity::getCreateTime);
        if(queryDTO.getReviewType() != null){
            if(queryDTO.getReviewType() == 2){
                queryWrapper.ge(ProductReviewEntity::getRating, 4);
            }else if(queryDTO.getReviewType() == 1){
                queryWrapper.le(ProductReviewEntity::getRating, 3);
            }
        }
        Page<ProductReviewEntity> page = new Page<>(queryDTO.getCurrent(), queryDTO.getPageSize());
        IPage<ProductReviewEntity> entityPage = page(page, queryWrapper);
        mainReviews = entityPage.getRecords();


        Long totalCount = productReviewMapper.getTotalCountByProductId(queryDTO.getProductId());

        List<ProductReviewVO> voList = new ArrayList<>();
        for (ProductReviewEntity mainReview : mainReviews) {
            ProductReviewVO vo = convertToVO(mainReview);
            List<ProductReviewEntity> appendReviews = productReviewMapper.getAppendReviewsByParentId(mainReview.getId());
            List<ProductReviewVO> appendReviewVOs = appendReviews.stream()
                    .map(this::convertToVO)
                    .collect(Collectors.toList());
            vo.setAppendReviews(appendReviewVOs);
            voList.add(vo);
        }

        Page<ProductReviewVO> resultPage = new Page<>(queryDTO.getCurrent(), queryDTO.getPageSize(), totalCount);
        resultPage.setRecords(voList);
        return resultPage;
    }

    /**
     * 从数据库加载评价统计数据
     * 使用 CompletableFuture 并行查询优化性能
     * 
     * @param productId 产品 ID
     * @return 评价统计 VO 对象
     */
    private ProductReviewStatsVO loadReviewStatsFromDB(Long productId) {
        CompletableFuture<Long> totalCountFuture = CompletableFuture.supplyAsync(
                () -> productReviewMapper.getTotalCountByProductId(productId),
                threadPoolTaskExecutor
        );
        
        CompletableFuture<BigDecimal> averageRatingFuture = CompletableFuture.supplyAsync(
                () -> productReviewMapper.getAverageRatingByProductId(productId),
                threadPoolTaskExecutor
        );
        
        CompletableFuture<Long> positiveCountFuture = CompletableFuture.supplyAsync(
                () -> productReviewMapper.selectCount(new LambdaQueryWrapper<ProductReviewEntity>()
                        .eq(ProductReviewEntity::getProductId, productId)
                        .eq(ProductReviewEntity::getIsDeleted, false)
                        .ge(ProductReviewEntity::getRating, 4)),
                threadPoolTaskExecutor
        );
        
        CompletableFuture.allOf(totalCountFuture, averageRatingFuture, positiveCountFuture).join();
        
        Long totalCount = totalCountFuture.join();
        BigDecimal averageRating = averageRatingFuture.join();
        Long positiveCount = positiveCountFuture.join();
        
        BigDecimal positiveRate = totalCount != null && totalCount > 0 && positiveCount != null 
                ? new BigDecimal(positiveCount).divide(new BigDecimal(totalCount), 2, RoundingMode.HALF_UP) 
                : BigDecimal.ZERO;
        
        ProductReviewStatsVO statsVO = new ProductReviewStatsVO();
        statsVO.setTotalCount(totalCount);
        statsVO.setPositiveRate(positiveRate);
        statsVO.setAverageRating(averageRating != null ? averageRating.setScale(1, RoundingMode.HALF_UP) : BigDecimal.ZERO);
        
        return statsVO;
    }

    /**
     * 将评价实体转换为 VO 对象
     * 复制基本属性，解析图片列表，补充用户昵称和头像信息
     *
     * @param entity 评价实体对象
     * @return 评价 VO 对象
     */
    private ProductReviewVO convertToVO(ProductReviewEntity entity) {
        ProductReviewVO vo = new ProductReviewVO();
        BeanUtil.copyProperties(entity, vo);

        vo.setImageList(entity.getImages());

        User user = userMapper.selectById(entity.getUserId());
        if (user != null) {
            vo.setUserNickname(user.getUsername());
            vo.setUserAvatar(user.getAvatar());
        }

        return vo;
    }

    /**
     * 清除产品评价相关缓存
     * 删除与产品 ID 相关的评价列表缓存和统计缓存
     *
     * @param productId 产品 ID
     */
    private void clearReviewCache(Long productId) {
        if (productId != null) {
            cacheClient.deleteByPattern(RedisKeyConst.PRODUCT_REVIEW_KEY + productId + "*");
            cacheClient.deleteByPattern(RedisKeyConst.PRODUCT_REVIEW_STATS_KEY + productId);
        }
    }
}