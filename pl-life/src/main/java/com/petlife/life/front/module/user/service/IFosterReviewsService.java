package com.petlife.life.front.module.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.user.domain.Form.FosterReviewForm;
import com.petlife.life.front.module.user.domain.entity.FosterReviews;
import com.petlife.life.front.module.user.domain.vo.FosterReviewVO;

public interface IFosterReviewsService extends IService<FosterReviews> {
    ResponseDTO<String> submitReview(Long userId, FosterReviewForm form);

    ResponseDTO<FosterReviewVO> getReviewDetail(Long userId, Long orderNo);

    ResponseDTO<PageResult<FosterReviewVO>> getReviewList(Long serviceId, Integer pageNum, Integer pageSize);
}
