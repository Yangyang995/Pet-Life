package com.petlife.life.front.module.travel.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.base.handler.BusinessException;
import com.petlife.life.front.module.travel.domain.dto.ProductReviewAppendDTO;
import com.petlife.life.front.module.travel.domain.dto.ProductReviewDTO;
import com.petlife.life.front.module.travel.domain.dto.ProductReviewQueryDTO;
import com.petlife.life.front.module.travel.domain.vo.ProductReviewStatsVO;
import com.petlife.life.front.module.travel.domain.vo.ProductReviewVO;
import com.petlife.life.front.module.travel.service.ProductReviewIService;
import com.petlife.life.front.module.user.domain.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/travel/review")
@Tag(name = "产品评价接口")
public class ProductReviewController {

    private final ProductReviewIService productReviewIService;

    @PostMapping("/create")
    @Operation(summary = "创建评价")
    public ResponseDTO<ProductReviewVO> createReview(@RequestBody @Validated ProductReviewDTO dto) {
        Long userId = requireUserId();
        return ResponseDTO.success(productReviewIService.createReview(dto, userId));
    }

    @PostMapping("/append")
    @Operation(summary = "追加评价")
    public ResponseDTO<ProductReviewVO> appendReview(@RequestBody @Validated ProductReviewAppendDTO dto) {
        Long userId = requireUserId();
        return ResponseDTO.success(productReviewIService.appendReview(dto, userId));
    }

    @DeleteMapping("/{reviewId}")
    @Operation(summary = "删除评价")
    public ResponseDTO<Boolean> deleteReview(@PathVariable Long reviewId) {
        Long userId = requireUserId();
        productReviewIService.deleteReview(reviewId, userId);
        return ResponseDTO.success(true);
    }

    @PostMapping("/{reviewId}/restore")
    @Operation(summary = "恢复评价")
    public ResponseDTO<Boolean> restoreReview(@PathVariable Long reviewId) {
        Long userId = requireUserId();
        productReviewIService.restoreReview(reviewId, userId);
        return ResponseDTO.success(true);
    }

    @GetMapping("/{reviewId}")
    @Operation(summary = "评价详情")
    public ResponseDTO<ProductReviewVO> getReviewDetail(@PathVariable Long reviewId) {
        Long userId = requireUserId();
        return ResponseDTO.success(productReviewIService.getReviewDetail(reviewId, userId));
    }

    @GetMapping("/page")
    @Operation(summary = "产品评价分页")
    public ResponseDTO<IPage<ProductReviewVO>> pageReviews(@Validated ProductReviewQueryDTO queryDTO) {
        return ResponseDTO.success(productReviewIService.pageReviews(queryDTO));
    }

    @GetMapping("/stats/{productId}")
    @Operation(summary = "产品评价统计")
    public ResponseDTO<ProductReviewStatsVO> getReviewStats(@PathVariable Long productId) {
        return ResponseDTO.success(productReviewIService.getReviewStats(productId));
    }

    @GetMapping("/my")
    @Operation(summary = "我的评价")
    public ResponseDTO<IPage<ProductReviewVO>> pageMyReviews(
            @Parameter(description = "状态：0-正常，1-已删除，不传查全部") @RequestParam(required = false) Integer status,
            @Parameter(description = "页码，从1开始") @RequestParam(defaultValue = "1") long current,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") long size) {
        Long userId = requireUserId();
        return ResponseDTO.success(productReviewIService.pageMyReviews(userId, status, current, size));
    }

    private static Long requireUserId() {
        UserVO user = UserHolder.getUser();
        if (user == null) {
            throw new BusinessException("请先登录");
        }
        return user.getId();
    }
}