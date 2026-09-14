package com.petlife.life.front.module.chat.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.chat.doamin.Form.ChatMessageForm;
import com.petlife.life.front.module.chat.doamin.entity.ChatMsg;
import com.petlife.life.front.module.chat.doamin.vo.*;
import com.petlife.life.front.module.shop.module_product.domain.vo.ShopProductVO;
import com.petlife.life.front.module.user.domain.vo.FosterServicesVO;

import java.util.Map;

public interface IChatMsgService extends IService<ChatMsg> {
    ResponseDTO<String> sendFosterMessage(Long senderId, ChatMessageForm chatMsg);

    ResponseDTO<IPage<ChatMessageVO>> getFosterChatMsg(Long senderId, Long receiverId, Integer pageNum, Integer pageSize);

    ResponseDTO<String> sendShopMessage(Long senderId, ChatMessageForm chatMsg);

    ResponseDTO<IPage<ChatMessageVO>> getShopChatMsg(Long senderId, Long receiverId, Integer pageNum, Integer pageSize);

    ResponseDTO<IPage<Map<String, Object>>> getShopList(Long senderId, Integer pageNum, Integer pageSize);

    ResponseDTO<IPage<ShopProductsVO>> getShopProducts(Long shopId, Integer pageNum, Integer pageSize);

    ResponseDTO<String> sendShopProductMessage(Long senderId, Long receiverId, Long productId);

    ResponseDTO<IPage<Map<String, Object>>> getFosterList(Long senderId, Integer pageNum, Integer pageSize);

    ResponseDTO<IPage<FosterServicesVO>> getFosterServices(Long fosterProviderId, Integer pageNum, Integer pageSize);

    ResponseDTO<String> sendFosterServiceMessage(Long senderId, Long receiverId, Long fosterServiceId);

    ResponseDTO<ShopInformationVO> getShopInformation(Long shopUserId);

    ResponseDTO<FosterInformationVO> getFosterInformation(Long fosterUserId);
}
