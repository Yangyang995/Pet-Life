package com.petlife.life.front.module.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.constant.SystemConstant;
import com.petlife.life.front.module.foster.domain.entity.FosterProviderEntity;
import com.petlife.life.front.module.foster.mapper.FosterProviderMapper;
import com.petlife.life.front.module.user.domain.Form.FosterReviewForm;
import com.petlife.life.front.module.user.domain.entity.FosterOrders;
import com.petlife.life.front.module.user.domain.entity.FosterReviews;
import com.petlife.life.front.module.user.domain.vo.FosterReviewVO;
import com.petlife.life.front.module.user.mapper.FosterOrdersMapper;
import com.petlife.life.front.module.user.mapper.FosterReviewsMapper;
import com.petlife.life.front.module.user.service.IFosterReviewsService;
import com.petlife.life.front.module.file.service.MinIoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Primary
public class FosterReviewsServiceImpl extends ServiceImpl<FosterReviewsMapper, FosterReviews> implements IFosterReviewsService {

    private static final Logger logger = LoggerFactory.getLogger(FosterReviewsServiceImpl.class);


    @Autowired
    private FosterOrdersMapper fosterOrdersMapper;
    @Autowired
    private FosterReviewsMapper fosterReviewsMapper;
    @Autowired
    private MinIoService minIoService;
    @Autowired
    private FosterProviderMapper fosterProviderMapper;


    @Override
    public ResponseDTO<String> submitReview(Long userId, FosterReviewForm form) {
        if (form.getServiceScore() == null || form.getEnvironmentScore() == null || form.getCommunicationScore() == null) {
            return ResponseDTO.fail("请完整填写评价");
        }
        if (form.getComment() == null || form.getComment().isEmpty()) {
            return ResponseDTO.fail("请填写评价内容");
        }
        List<MultipartFile> reviewPhotos = form.getReviewPhotos();
        if (reviewPhotos == null || reviewPhotos.isEmpty()) {
            return ResponseDTO.fail("请上传评价图片");
        }
        // 1. 校验订单是否存在+归属当前用户+已完成（仅已完成订单可评价）
        LambdaQueryWrapper<FosterOrders> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.eq(FosterOrders::getOrderNo, form.getOrderNo())
                .eq(FosterOrders::getUserId, userId)
                .eq(FosterOrders::getOrderStatus, 3);
        FosterOrders order = fosterOrdersMapper.selectOne(orderWrapper);
        if (order == null) {
            return ResponseDTO.fail("订单不存在/未完成/无评价权限");
        }
        // 2. 校验是否已评价
        LambdaQueryWrapper<FosterReviews> reviewWrapper = new LambdaQueryWrapper<>();
        reviewWrapper.eq(FosterReviews::getOrderNo, form.getOrderNo());
        if (fosterReviewsMapper.selectCount(reviewWrapper) > 0) {
            return ResponseDTO.fail("该订单已评价，不可重复提交");
        }
        // 3. 计算综合评分
        BigDecimal overallScore = new BigDecimal(
                (form.getServiceScore() + form.getEnvironmentScore() + form.getCommunicationScore()) / 3.0
        ).setScale(2, RoundingMode.HALF_UP);
        // 4. 封装评价对象
        FosterReviews review = new FosterReviews();
        review.setOrderNo(form.getOrderNo());
        review.setUserId(userId);
        review.setProviderId(order.getProviderId());
        review.setServiceId(order.getServiceId());
        review.setServiceScore(form.getServiceScore());
        review.setEnvironmentScore(form.getEnvironmentScore());
        review.setCommunicationScore(form.getCommunicationScore());
        review.setOverallScore(overallScore);
        review.setComment(form.getComment());
        List<String> reviewPhotosUrl = new ArrayList<>();
        if (reviewPhotos != null && !reviewPhotos.isEmpty()) {
            for (MultipartFile file : reviewPhotos) {
                if (!minIoService.isAllowedFile(file, "picture")) {
                    return ResponseDTO.fail("文件格式不正确: " + file.getOriginalFilename());
                }
                if (file.getSize() > SystemConstant.MAX_PICTURE_SIZE) {
                    return ResponseDTO.fail("文件大小超出限制: " + file.getOriginalFilename());
                }
                try {
                    String uploadUrl = minIoService.uploadFile(file);
                    reviewPhotosUrl.add(uploadUrl);
                } catch (Exception e) {
                    logger.error("文件上传失败: {}", file.getOriginalFilename(), e);
                    return ResponseDTO.fail(file.getOriginalFilename() + "上传失败");
                }
            }
        }
        review.setReviewPhotosList(reviewPhotosUrl);
        review.setStatus(1);
        review.setCreateTime(LocalDateTime.now());
        review.setUpdatedAt(LocalDateTime.now());
        fosterReviewsMapper.insert(review);
        // 5. 更新寄养方的评分
        Long providerId = order.getProviderId();
        // 5.1 查询该寄养方的所有有效评价
        LambdaQueryWrapper<FosterReviews> providerReviewWrapper = new LambdaQueryWrapper<>();
        providerReviewWrapper.eq(FosterReviews::getProviderId, providerId)
                .eq(FosterReviews::getStatus, 1);
        List<FosterReviews> providerReviews = fosterReviewsMapper.selectList(providerReviewWrapper);
        if (!providerReviews.isEmpty()) {
            // 5.2 计算各评分的平均值
            int totalCount = providerReviews.size();
            // 服务评分总和
            int serviceScoreSum = providerReviews.stream().mapToInt(FosterReviews::getServiceScore).sum();
            // 环境评分总和
            int environmentScoreSum = providerReviews.stream().mapToInt(FosterReviews::getEnvironmentScore).sum();
            // 沟通评分总和
            int communicationScoreSum = providerReviews.stream().mapToInt(FosterReviews::getCommunicationScore).sum();
            // 综合评分总和
            BigDecimal overallScoreSum = providerReviews.stream()
                    .map(FosterReviews::getOverallScore)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 计算平均值（保留2位小数）
            BigDecimal avgServiceScore = new BigDecimal(serviceScoreSum / (double) totalCount)
                    .setScale(2, RoundingMode.HALF_UP);
            BigDecimal avgEnvironmentScore = new BigDecimal(environmentScoreSum / (double) totalCount)
                    .setScale(2, RoundingMode.HALF_UP);
            BigDecimal avgCommunicationScore = new BigDecimal(communicationScoreSum / (double) totalCount)
                    .setScale(2, RoundingMode.HALF_UP);
            BigDecimal avgOverallScore = overallScoreSum.divide(new BigDecimal(totalCount), 2, RoundingMode.HALF_UP);
            FosterProviderEntity provider = fosterProviderMapper.selectById(providerId);
            provider.setServiceScore(avgServiceScore);
            provider.setEnvironmentScore(avgEnvironmentScore);
            provider.setCommunicationScore(avgCommunicationScore);
            provider.setTotalScore(avgOverallScore);
            provider.setReviewCount(provider.getReviewCount() + 1);
            fosterProviderMapper.updateById(provider);
        }
        return ResponseDTO.success("评价提交成功");
    }

     @Override
    public ResponseDTO<FosterReviewVO> getReviewDetail(Long userId, Long orderNo) {
        LambdaQueryWrapper<FosterReviews> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FosterReviews::getUserId, userId)
                .eq(FosterReviews::getOrderNo, orderNo);
        FosterReviews review = fosterReviewsMapper.selectOne(wrapper);
        if (review == null) {
            return ResponseDTO.fail("评价不存在");
        }
        FosterReviewVO vo = new FosterReviewVO();
        vo.setOrderNo(review.getOrderNo());
        vo.setServiceScore(review.getServiceScore());
        vo.setEnvironmentScore(review.getEnvironmentScore());
        vo.setCommunicationScore(review.getCommunicationScore());
        vo.setComment(review.getComment());
        vo.setReviewPhotos(review.getReviewPhotos());
        return ResponseDTO.success(vo);
    }

    @Override
    public ResponseDTO<PageResult<FosterReviewVO>> getReviewList(Long serviceId, Integer pageNum, Integer pageSize) {
        if(serviceId == null){
            return ResponseDTO.fail("服务ID不能为空");
        }
        Page<FosterReviews> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<FosterReviews> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FosterReviews::getServiceId, serviceId)
                .eq(FosterReviews::getStatus, 1)
                .orderByDesc(FosterReviews::getCreateTime);
        page=fosterReviewsMapper.selectPage(page, wrapper);
        if(page.getRecords() == null || page.getRecords().isEmpty()){
            return ResponseDTO.success(new PageResult<>());
        }
        IPage<FosterReviewVO> voPage = page.convert(FosterReviewVO::from);
        return ResponseDTO.success(PageResult.of(
                voPage.getCurrent(),
                voPage.getSize(),
                voPage.getTotal(),
                voPage.getPages(),
                voPage.getRecords()
        ));

    }
}
