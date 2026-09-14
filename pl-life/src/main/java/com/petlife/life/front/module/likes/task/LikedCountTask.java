package com.petlife.life.front.module.likes.task;


import com.petlife.life.front.module.likes.service.LikesRecordService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class LikedCountTask {

    private final LikesRecordService likesRecordService;
    private static final List<String> LIKE_TYPE_LIST = List.of("order.review");
    private static final int MAX_BIZ_SIZE = 30;


    @XxlJob("likedCountUpdateTask")
    public void updateLikedCount() {
        for(String likeType : LIKE_TYPE_LIST)
            likesRecordService.readLikedCountAndSendMessage(likeType,MAX_BIZ_SIZE);
    }
}
