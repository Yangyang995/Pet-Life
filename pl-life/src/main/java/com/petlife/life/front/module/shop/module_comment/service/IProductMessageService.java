package com.petlife.life.front.module.shop.module_comment.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.shop.module_comment.domain.entity.ProductMessageEntity;
import com.petlife.life.front.module.shop.module_comment.domain.form.ReplyMessageForm;
import com.petlife.life.front.module.shop.module_comment.domain.form.UserMessageForm;
import com.petlife.life.front.module.shop.module_comment.domain.form.UserMessageListForm;
import com.petlife.life.front.module.shop.module_comment.domain.vo.UserMessageListVO;

public interface IProductMessageService extends IService<ProductMessageEntity> {

    // 用户发布留言
    ResponseDTO<String> userSubmitMessage(UserMessageForm userMessageForm);

    // 查看商品留言列表
    ResponseDTO<PageResult<UserMessageListVO>> userViewMessageList(UserMessageListForm userMessageListForm);

    // 用户删除留言
    ResponseDTO<String> userDeleteMessage(String messageId);

    // 用户回复留言
    ResponseDTO<String> userReplyMessage(ReplyMessageForm replyMessageForm);
}
