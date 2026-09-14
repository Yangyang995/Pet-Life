package com.petlife.life.front.module.chat.controller;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.life.front.module.chat.doamin.Form.ChatMessageForm;
import com.petlife.life.front.module.chat.doamin.vo.*;
import com.petlife.life.front.module.chat.service.IChatMsgService;
import com.petlife.life.front.module.shop.module_product.domain.vo.ShopProductVO;
import com.petlife.life.front.module.user.domain.vo.FosterServicesVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@Tag(name = "聊天消息接口")
public class ChatMsgController {

    @Autowired
    private IChatMsgService chatMsgService;

    @PostMapping("/sendFosterMessage")
    @Operation(summary = "发送寄养聊天消息")
    public ResponseDTO<String> sendFosterMessage(@ModelAttribute ChatMessageForm chatMsg) {
        Long senderId = UserHolder.getUser().getId();
        return chatMsgService.sendFosterMessage(senderId, chatMsg);
    }

    @GetMapping("/getFosterChatMsg")
    @Operation(summary = "查看寄养聊天记录")
    public ResponseDTO<IPage<ChatMessageVO>> getFosterChatMsg(@RequestParam Long receiverId,
                                                              @RequestParam(defaultValue = "1") Integer pageNum,
                                                              @RequestParam(defaultValue = "10") Integer pageSize) {
        Long senderId = UserHolder.getUser().getId();
        return chatMsgService.getFosterChatMsg(senderId, receiverId, pageNum, pageSize);
    }

    @PostMapping("/sendShopMessage")
    @Operation(summary = "发送店铺聊天消息")
    public ResponseDTO<String> sendShopMessage(@ModelAttribute ChatMessageForm chatMsg) {
        Long senderId = UserHolder.getUser().getId();
        return chatMsgService.sendShopMessage(senderId, chatMsg);
    }

    @GetMapping("/getShopChatMsg")
    @Operation(summary = "查看店铺聊天记录")
    public ResponseDTO<IPage<ChatMessageVO>> getShopChatMsg(@RequestParam Long receiverId,
                                                            @RequestParam(defaultValue = "1") Integer pageNum,
                                                            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long senderId = UserHolder.getUser().getId();
        return chatMsgService.getShopChatMsg(senderId, receiverId, pageNum, pageSize);
    }

    @GetMapping("/getFosterList")
    @Operation(summary = "查看与寄养商家的聊天列表")
    public ResponseDTO<IPage<Map<String, Object>>> getFosterList(@RequestParam(defaultValue = "1") Integer pageNum,
                                                               @RequestParam(defaultValue = "10") Integer pageSize) {
        Long senderId = UserHolder.getUser().getId();
        return chatMsgService.getFosterList(senderId, pageNum, pageSize);
    }

    @GetMapping("/getFosterServices")
    @Operation(summary = "查看寄养服务列表")
    public ResponseDTO<IPage<FosterServicesVO>> getFosterServices(@RequestParam Long fosterProviderId,
                                                                  @RequestParam(defaultValue = "1") Integer pageNum,
                                                                  @RequestParam(defaultValue = "10") Integer pageSize) {
        return chatMsgService.getFosterServices(fosterProviderId, pageNum, pageSize);
    }

    @PostMapping("/sendFosterServiceMessage")
    @Operation(summary = "发送寄养服务消息")
    public ResponseDTO<String> sendFosterServiceMessage(@RequestParam Long receiverId,
                                                      @RequestParam Long fosterServiceId) {
        Long senderId = UserHolder.getUser().getId();
        return chatMsgService.sendFosterServiceMessage(senderId, receiverId, fosterServiceId);
    }


    @GetMapping("/getShopList")
    @Operation(summary = "查看与店铺商家的聊天列表")
    public ResponseDTO<IPage<Map<String, Object>>> getShopList(@RequestParam(defaultValue = "1") Integer pageNum,
                                                               @RequestParam(defaultValue = "10") Integer pageSize) {
        Long senderId = UserHolder.getUser().getId();
        return chatMsgService.getShopList(senderId, pageNum, pageSize);
    }

    @GetMapping("/getShopProducts")
    @Operation(summary = "查看店铺商品列表")
    public ResponseDTO<IPage<ShopProductsVO>> getShopProducts(@RequestParam Long shopId,
                                                              @RequestParam(defaultValue = "1") Integer pageNum,
                                                              @RequestParam(defaultValue = "10") Integer pageSize) {
        return chatMsgService.getShopProducts(shopId, pageNum, pageSize);
    }

    @PostMapping("/sendShopProductMessage")
    @Operation(summary = "发送店铺商品消息")
    public ResponseDTO<String> sendShopProductMessage(@RequestParam Long receiverId,
                                                      @RequestParam Long productId) {
        Long senderId = UserHolder.getUser().getId();
        return chatMsgService.sendShopProductMessage(senderId, receiverId, productId);
    }

    @GetMapping("/getShopInformation")
    @Operation(summary = "查看店铺基础信息")
    public ResponseDTO<ShopInformationVO> getShopInformation(@RequestParam Long shopUserId) {
        return chatMsgService.getShopInformation(shopUserId);
    }

    @GetMapping("/getFosterInformation")
    @Operation(summary = "查看寄养商家基础信息")
    public ResponseDTO<FosterInformationVO> getFosterInformation(@RequestParam Long fosterUserId) {
        return chatMsgService.getFosterInformation(fosterUserId);
    }
}
