package com.petlife.life.front.module.likes.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.likes.domain.LikesRecord;
import com.petlife.life.front.module.likes.domain.dto.LikesRecordDTO;

/**
* @author hh
* @description 针对表【t_likes_record】的数据库操作Service
* @createDate 2026-04-02 15:47:05
*/
public interface LikesRecordService extends IService<LikesRecord> {

    ResponseDTO<Boolean> likeOrCancel(Long userId,LikesRecordDTO likesRecordDto);
    void readLikedCountAndSendMessage(String likeType,int maxBizSize);
}
