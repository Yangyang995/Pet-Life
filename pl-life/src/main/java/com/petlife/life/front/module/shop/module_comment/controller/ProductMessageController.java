package com.petlife.life.front.module.shop.module_comment.controller;

import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.shop.module_comment.domain.form.CommentListForm;
import com.petlife.life.front.module.shop.module_comment.domain.form.ReplyMessageForm;
import com.petlife.life.front.module.shop.module_comment.domain.form.UserMessageForm;
import com.petlife.life.front.module.shop.module_comment.domain.form.UserMessageListForm;
import com.petlife.life.front.module.shop.module_comment.domain.vo.CommentListVO;
import com.petlife.life.front.module.shop.module_comment.domain.vo.UserMessageListVO;
import com.petlife.life.front.module.shop.module_comment.service.IProductMessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * ProductMessageController
 * </p>
 * 商品留言控制类
 * @author han
 * @Date 2026/3/26 16:23
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/shop/product/message")
@Tag(name = "前台业务-电商模块-商品留言模块",description = "商品留言模块相关接口")
public class ProductMessageController {

    private final IProductMessageService productMessageService;


    @Operation(summary = "用户发布留言",description = "用户在商品页面发布评论/留言(无需购买商品)")
    @PostMapping("/user-submit-message")
    public ResponseDTO<String> userSubmitMessage(@RequestBody @Validated UserMessageForm userMessageForm){
        return productMessageService.userSubmitMessage(userMessageForm);
    }


    @Operation(summary = "查看商品留言列表",description = "分页查看商品的留言列表(同时列表也会显示评价记录)")
    @PostMapping("/user-view-message-list")
    public ResponseDTO<PageResult<UserMessageListVO>> userViewMessageList(@RequestBody @Validated UserMessageListForm userMessageListForm){
        return productMessageService.userViewMessageList(userMessageListForm);
    }


    @Operation(summary = "用户删除留言/评论",description = "用户删除自己发布的留言/评论(已有回复的留言不能删除)")
    @PostMapping("/user-delete-message/{messageId}")
    public ResponseDTO<String> userDeleteMessage(@PathVariable String messageId){
        return productMessageService.userDeleteMessage(messageId);
    }


    @Operation(summary = "回复留言/评论",description = "用户回复某条留言/评论")
    @PostMapping("/user-reply-message")
    public ResponseDTO<String> userReplyMessage(@RequestBody @Validated ReplyMessageForm replyMessageForm){
        return productMessageService.userReplyMessage(replyMessageForm);
    }


    //TODO  留言统计功能

}
