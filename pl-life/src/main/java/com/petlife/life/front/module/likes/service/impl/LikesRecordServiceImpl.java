package com.petlife.life.front.module.likes.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.constant.RedisKeyConst;
import com.petlife.base.handler.BusinessException;
import com.petlife.life.front.module.likes.domain.LikesRecord;
import com.petlife.life.front.module.likes.domain.dto.LikedCountDTO;
import com.petlife.life.front.module.likes.domain.dto.LikesRecordDTO;
import com.petlife.life.front.module.likes.mapper.LikesRecordMapper;
import com.petlife.life.front.module.likes.service.LikesRecordService;
import groovy.util.logging.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
* @author hh
* @description 针对表【t_likes_record】的数据库操作Service实现
* @createDate 2026-04-02 15:47:05
*/
@Service
@Slf4j
@RequiredArgsConstructor
public class LikesRecordServiceImpl extends ServiceImpl<LikesRecordMapper, LikesRecord>
    implements LikesRecordService {

    private static final String LIKED_COUNT_KEY_TEMPLATE = "{}.count.key";
    private static final String LIKE_RECORD_EXCHANGE = "like.count.exchange";

    private final StringRedisTemplate redisTemplate;
    private final RabbitTemplate rabbitTemplate;


    @Override

    public ResponseDTO<Boolean> likeOrCancel(Long userId,LikesRecordDTO dto) {
        // 1.查询点赞记录
        try{
//            LikesRecord exist = this.getBaseMapper().selectOne(new LambdaQueryWrapper<LikesRecord>()
//                    .eq(LikesRecord::getUserId, userId)
//                    .eq(LikesRecord::getBizId, dto.getBizId())
//                    .eq(LikesRecord::getBizType, dto.getBizType())
//            );

            boolean isExist = Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(getLikedCountKey(dto), userId.toString()));
            log.debug("用户{}是否点赞过:{}"+userId +isExist);
            boolean res = isExist ? unlike(userId, dto) : like(userId, dto);
            if(!res){
                throw new BusinessException("点赞失败");
            }
            String  likeCountKey = getLikedCountKey(dto);


            // 3. 查询点赞数
            Long likedCount = redisTemplate.opsForSet()
                    .size(likeCountKey);
            if(likedCount == null) return ResponseDTO.success();
            //4. 更新缓存
            redisTemplate.opsForZSet().add(RedisKeyConst.LIKES_COUNT_KEY_PREFIX+dto.getBizType(), dto.getBizId().toString(),likedCount);
        }catch (Exception e){
            log.error("点赞失败:{}"+e.getMessage(), e);
            throw new BusinessException("点赞失败");
        }
        return ResponseDTO.success(true);
    }

    @Override
    public void readLikedCountAndSendMessage(String likeType, int maxBizSize) {
        // 1.读取并移除Redis中缓存的点赞总数
        String key = RedisKeyConst.LIKES_COUNT_KEY_PREFIX + likeType;
        Set<ZSetOperations.TypedTuple<String>> tuples = redisTemplate.opsForZSet().popMin(key, maxBizSize);
        if (CollectionUtils.isEmpty(tuples)) {
            return;
        }
        // 2.数据转换
        List<LikedCountDTO> list = new ArrayList<>(tuples.size());
        for (ZSetOperations.TypedTuple<String> tuple : tuples) {
            String bizId = tuple.getValue();
            Double likedTimes = tuple.getScore();
            if (bizId == null || likedTimes == null) {
                continue;
            }
            list.add( new LikedCountDTO(Long.valueOf(bizId), likedTimes.intValue()));
        }
        // 3.发送MQ消息
        rabbitTemplate.convertSendAndReceive(
                LIKE_RECORD_EXCHANGE,
                String.format(LIKED_COUNT_KEY_TEMPLATE, likeType),
                list);
    }

    private boolean like(Long userId,LikesRecordDTO dto){
        String key = getLikedCountKey(dto);
        LikesRecord likesRecord = new LikesRecord();
        likesRecord.setUserId(userId);
        likesRecord.setBizId(dto.getBizId());
        likesRecord.setBizType(dto.getBizType());
        boolean save = this.save(likesRecord);
        redisTemplate.opsForSet().add(key, userId.toString());
        return save;
    }
    private boolean unlike(Long userId,LikesRecordDTO dto){
        String key = getLikedCountKey(dto);
        boolean result = this.remove(new LambdaQueryWrapper<LikesRecord>().eq(LikesRecord::getUserId, userId).eq(LikesRecord::getBizId, dto.getBizId()).eq(LikesRecord::getBizType, dto.getBizType()));
        redisTemplate.opsForSet().remove(key,userId.toString());
        return result;
    }

    private String getLikedCountKey(LikesRecordDTO dto){
        return RedisKeyConst.LIKE_BIZ_KEY_PREFIX+dto.getBizType()+":"+dto.getBizId();
    }
}




