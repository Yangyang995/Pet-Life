package com.petlife.life.front.module.travel.listener;


import com.petlife.life.front.module.likes.domain.dto.LikedCountDTO;
import com.petlife.life.front.module.travel.domain.entity.ProductReviewEntity;
import com.petlife.life.front.module.travel.service.ProductReviewIService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class LikedListener {
    private final ProductReviewIService reviewIService;
    @RabbitListener(
            bindings = @QueueBinding(
                    value = @Queue(
                            name = "order.review.count.queue"
                    ),
                    exchange = @Exchange(
                            name = "liked.count.exchange"
                    ),
                    key = "order.review.count.key"
            )
    )
    public void handleLikedCount(List<LikedCountDTO> list) {
        log.debug("handleLikedCount: {}", list);
        List<ProductReviewEntity> replyList = new ArrayList<>(list.size());
        for (LikedCountDTO dto : list) {
            ProductReviewEntity review = new ProductReviewEntity();
            review.setId(dto.getBizId());
            review.setLikedCount(dto.getCount());
            replyList.add(review);
        }
        reviewIService.updateBatchById(replyList);
    }
}
