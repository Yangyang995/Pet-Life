package com.petlife.base.message.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.message.domain.entity.SseMessage;
import com.petlife.base.message.domain.form.MessageQueryForm;
import com.petlife.base.message.domain.form.MessageSendForm;
import com.petlife.base.message.domain.form.MessageSendFormTwo;
import com.petlife.base.message.domain.vo.MessageVO;

import java.util.List;

public interface ISseMessageService extends IService<SseMessage> {
    //发送站内消息(单播)
    ResponseDTO<String> sendMessage(MessageSendForm messageSendForm);

    //分页查询我的消息
    ResponseDTO<PageResult<MessageVO>> getMyMessage(MessageQueryForm queryForm);

    //获取用户未读消息数量
    ResponseDTO<Integer> getUnreadCount();

    //标记消息为已读
    ResponseDTO<String> markAsRead(String messageId);

    //将用户所有消息标记为已读
    ResponseDTO<String> markAllAsRead();

    //用户删除消息
    ResponseDTO<String> deleteMessage(String messageId);

    //批量删除消息
    ResponseDTO<String> batchDeleteMessages(List<String> messageIds);

    //发送广播消息(组播)
    ResponseDTO<String> sendBroadcastMessage(MessageSendForm messageSendForm);

    //获取消息详情
    ResponseDTO<MessageVO> getMessageDetail(String messageId);

    //用户撤回消息
    ResponseDTO<String> withdrawMessage(String messageId);
}
