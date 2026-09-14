package com.petlife.base.message.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petlife.base.message.domain.entity.SseMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SseMessageMapper extends BaseMapper<SseMessage> {
    // 统计未读消息数量
    int getUnreadMessageCount(Long receiverId);

    // 标记用户所有消息为已读
    void markAllAsReadByReceiverId(Long receiverId);

    // 删除单条消息
    int deleteMessageById(Long messageId);

    // 批量删除消息
    int batchDeleteMessages(@Param("messageIds") List<String> messageIds);

    //批量插入消息
    int batchInsert(List<SseMessage> batchMsgList);
}