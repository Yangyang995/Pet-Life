package com.petlife.life.front.module.travel.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.petlife.life.front.module.travel.domain.dto.ProductReviewAppendDTO;
import com.petlife.life.front.module.travel.domain.dto.ProductReviewDTO;
import com.petlife.life.front.module.travel.domain.dto.ProductReviewQueryDTO;
import com.petlife.life.front.module.travel.domain.entity.ProductReviewEntity;
import com.petlife.life.front.module.travel.domain.vo.ProductReviewStatsVO;
import com.petlife.life.front.module.travel.domain.vo.ProductReviewVO;

public interface ProductReviewIService extends IService<ProductReviewEntity> {

    ProductReviewVO createReview(ProductReviewDTO dto, Long userId);

    ProductReviewVO appendReview(ProductReviewAppendDTO dto, Long userId);

    void deleteReview(Long reviewId, Long userId);

    void restoreReview(Long reviewId, Long userId);

    ProductReviewVO getReviewDetail(Long reviewId, Long userId);

    IPage<ProductReviewVO> pageReviews(ProductReviewQueryDTO queryDTO);

    ProductReviewStatsVO getReviewStats(Long productId);

    IPage<ProductReviewVO> pageMyReviews(Long userId, Integer status, long current, long size);
}