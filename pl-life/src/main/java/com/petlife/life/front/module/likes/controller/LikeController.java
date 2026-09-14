package com.petlife.life.front.module.likes.controller;


import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.base.handler.BusinessException;
import com.petlife.life.front.module.likes.domain.dto.LikesRecordDTO;
import com.petlife.life.front.module.likes.service.impl.LikesRecordServiceImpl;
import com.petlife.life.front.module.user.domain.vo.UserVO;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/likes")
public class LikeController {

    private final LikesRecordServiceImpl likesRecordService;


    @RequestMapping("/like")
    public ResponseDTO<Boolean> like(LikesRecordDTO likesRecordDto){
        Long userId = checkUserID();
        return likesRecordService.likeOrCancel(userId,likesRecordDto);


    }

    private Long checkUserID(){
        UserVO user = UserHolder.getUser();
        if(user == null){
            throw new BusinessException("请先登录");
        }
        return user.getId();
    }
}
