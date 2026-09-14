package com.petlife.life.front.module.user.controller;

import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.life.front.module.user.domain.Form.FosterReviewForm;
import com.petlife.life.front.module.user.domain.entity.FosterReviews;
import com.petlife.life.front.module.user.domain.vo.FosterReviewVO;
import com.petlife.life.front.module.user.service.IFosterReviewsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user/fosterReviews")
@Tag(name="寄养评价接口")
public class FosterReviewsController {

    @Autowired
    private IFosterReviewsService fosterReviewsService;

    @PostMapping("/submitReview")
    @Operation(summary = "提交订单评价")
    public ResponseDTO<String> submitReview(@ModelAttribute FosterReviewForm form) {
        Long userId = UserHolder.getUser().getId();
        return fosterReviewsService.submitReview(userId, form);
    }

    @GetMapping("/getReviewList")
    @Operation(summary = "分页查看寄养评价列表")
    public ResponseDTO<PageResult<FosterReviewVO>> getReviewList(@RequestParam Long serviceId,
                                                                 @RequestParam(defaultValue = "1") Integer pageNum,
                                                                 @RequestParam(defaultValue = "10") Integer pageSize) {
        return fosterReviewsService.getReviewList(serviceId, pageNum, pageSize);
    }

    @GetMapping("/getReviewDetail")
    @Operation(summary = "查看订单评价详情")
    public ResponseDTO<FosterReviewVO> getReviewDetail(@RequestParam Long orderNo) {
        Long userId = UserHolder.getUser().getId();
        return fosterReviewsService.getReviewDetail(userId, orderNo);
    }



}
