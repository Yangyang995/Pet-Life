package com.petlife.life.front.module.chat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.config.MyWebSocketHandler;
import com.petlife.base.constant.SystemConstant;
import com.petlife.life.front.module.chat.doamin.Form.ChatMessageForm;
import com.petlife.life.front.module.chat.doamin.entity.*;
import com.petlife.life.front.module.chat.doamin.vo.*;
import com.petlife.life.front.module.chat.mapper.ChatMsgMapper;
import com.petlife.life.front.module.chat.mapper.ChatSessionMapper;
import com.petlife.life.front.module.chat.service.IChatMsgService;
import com.petlife.life.front.module.foster.domain.entity.FosterProviderEntity;
import com.petlife.life.front.module.foster.mapper.FosterProviderMapper;
import com.petlife.life.front.module.shop.module_product.domain.entity.ProductEntity;
import com.petlife.life.front.module.shop.module_product.domain.entity.ShopEntity;
import com.petlife.life.front.module.shop.module_product.mapper.ProductMapper;
import com.petlife.life.front.module.shop.module_product.mapper.ShopMapper;
import com.petlife.life.front.module.user.domain.entity.FosterServices;
import com.petlife.life.front.module.user.domain.entity.User;
import com.petlife.life.front.module.user.domain.vo.FosterServicesVO;
import com.petlife.life.front.module.user.mapper.FosterServicesMapper;
import com.petlife.life.front.module.user.mapper.UserMapper;
import com.petlife.life.front.module.file.service.MinIoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@Primary
public class ChatMsgServiceImpl extends ServiceImpl<ChatMsgMapper, ChatMsg> implements IChatMsgService {

    private static final Logger logger = LoggerFactory.getLogger(ChatMsgServiceImpl.class);

    @Autowired
    private ChatSessionMapper chatSessionMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private MinIoService minIoService;
    @Autowired
    private ChatMsgMapper chatMsgMapper;
    @Autowired
    private ShopMapper shopMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private FosterProviderMapper fosterProviderMapper;
    @Autowired
    private FosterServicesMapper fosterServicesMapper;

    @Override
    public ResponseDTO<String> sendFosterMessage(Long senderId, ChatMessageForm chatMsg) {
        if(senderId==null){
            return ResponseDTO.fail("用户未登录");
        }
        Long receiverId = chatMsg.getReceiverId();
        if(receiverId==null){
            return ResponseDTO.fail("接收者ID不能为空");
        }
        String content = chatMsg.getContent();
        MultipartFile image = chatMsg.getImage();
        MultipartFile video = chatMsg.getVideo();
        boolean hasContent = (content != null && !content.trim().isEmpty())
                || (image != null && !image.isEmpty())
                || (video != null && !video.isEmpty());
        if(!hasContent){
            return ResponseDTO.fail("消息内容不能为空");
        }
        User sender = userMapper.selectById(senderId);
        if (sender == null) {
            return ResponseDTO.fail("发送者不存在");
        }
        String senderUsername = sender.getUsername();
        String senderAvatar = sender.getAvatar();

        //处理会话：查询或创建会话
        // 会话的user1_id和user2_id要按“小ID在前、大ID在后”存储（避免重复会话）
        Long user1Id = Math.min(senderId, receiverId);
        Long user2Id = Math.max(senderId, receiverId);
        ChatSession session = chatSessionMapper.selectOne(
                Wrappers.lambdaQuery(ChatSession.class)
                        .eq(ChatSession::getUser1Id, user1Id)
                        .eq(ChatSession::getUser2Id, user2Id)
                        .eq(ChatSession::getType, 1)
        );
        // 若会话不存在，则创建新会话
        if (session == null) {
            session = new ChatSession();
            session.setUser1Id(user1Id);
            session.setUser2Id(user2Id);
            session.setIsDeleted(0);
            session.setType(1);
            chatSessionMapper.insert(session);
        }
        Long sessionId = session.getSessionId();
        ChatMsg chatMsgEntity = new ChatMsg();
        chatMsgEntity.setSessionId(sessionId);
        chatMsgEntity.setSenderId(senderId);
        chatMsgEntity.setSenderUsername(senderUsername);
        chatMsgEntity.setSenderAvatar(senderAvatar);
        chatMsgEntity.setReceiverId(receiverId);
        chatMsgEntity.setType(1);
        if(content!=null){
            chatMsgEntity.setContent(chatMsg.getContent());
        }
        if(image != null && !image.isEmpty()){
            if(!minIoService.isAllowedFile(image, "picture")){
                return ResponseDTO.fail("图片格式错误");
            }
            if (image.getSize() > SystemConstant.MAX_PICTURE_SIZE) {
                return ResponseDTO.fail("文件大小超出限制");
            }
            try {
                String uploadUrl = minIoService.uploadFile(image);
                chatMsgEntity.setImage(uploadUrl);
            } catch (Exception e) {
                logger.error("文件上传失败: {}", image.getOriginalFilename(), e);
                return ResponseDTO.fail(image.getOriginalFilename() + "上传失败");
            }
        }
        if(video != null && !video.isEmpty()){
            if(!minIoService.isAllowedFile(video, "video")){
                return ResponseDTO.fail("视频格式错误");
            }
            if (video.getSize() > SystemConstant.MAX_VIDEO_SIZE) {
                return ResponseDTO.fail("文件大小超出限制");
            }
            try {
                String uploadUrl = minIoService.uploadFile(video);
                chatMsgEntity.setVideo(uploadUrl);
            } catch (Exception e) {
                logger.error("文件上传失败: {}", video.getOriginalFilename(), e);
                return ResponseDTO.fail(video.getOriginalFilename() + "上传失败");
            }
        }
        chatMsgEntity.setIsRead(0);
        chatMsgEntity.setSendTime(LocalDateTime.now());
        chatMsgEntity.setIsDeleted(0);
        this.save(chatMsgEntity);
        //更新会话的“最后一条消息”和“未读计数”
        ChatSession updateSession = new ChatSession();
        updateSession.setSessionId(sessionId);
        // 最后一条消息内容
        String lastMsgContent =null;
        if (content != null && !content.trim().isEmpty()) {
            lastMsgContent = content;
// 2. 再判断图片是否有效（有实际文件）
        } else if (image != null && !image.isEmpty()) {
            lastMsgContent = "[图片]";
// 3. 最后判断视频是否有效（有实际文件）
        } else if (video != null && !video.isEmpty()) {
            lastMsgContent = "[视频]";
        }
        updateSession.setLastMsgContent(lastMsgContent);
        updateSession.setLastMsgTime(LocalDateTime.now());
        chatSessionMapper.updateById(updateSession);

        WebSocketMessage webSocketMessage = new WebSocketMessage(
                senderId, senderUsername, senderAvatar, receiverId,
                content, chatMsgEntity.getImage(), chatMsgEntity.getVideo()
        );
        //序列化为 JSON 并推送
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            String json = objectMapper.writeValueAsString(webSocketMessage);
            MyWebSocketHandler.sendMessageToUser(receiverId, json);
        } catch (Exception e) {
            return ResponseDTO.fail("消息推送失败");
        }
        //返回成功
        return ResponseDTO.success("消息发送成功");

    }

    @Override
    public ResponseDTO<IPage<ChatMessageVO>> getFosterChatMsg(Long senderId, Long receiverId, Integer pageNum, Integer pageSize) {
        if(senderId.equals(receiverId)){
            return ResponseDTO.fail("不能查看自己与自己的聊天记录");
        }
        //查询会话ID（按user1Id小、user2Id大的规则匹配）
        Long user1Id = Math.min(senderId, receiverId);
        Long user2Id = Math.max(senderId, receiverId);
        ChatSession session = chatSessionMapper.selectOne(
                new LambdaQueryWrapper<ChatSession>()
                        .eq(ChatSession::getUser1Id, user1Id)
                        .eq(ChatSession::getUser2Id, user2Id)
                        .eq(ChatSession::getIsDeleted, 0) // 未删除的会话
                        .eq(ChatSession::getType, 1)
               );
        if (session == null) {
            // 没有会话，返回空分页
            Page<ChatMessageVO> emptyPage = new Page<>(pageNum, pageSize);
            emptyPage.setTotal(0);
            return ResponseDTO.success(emptyPage);
        }
        Long sessionId = session.getSessionId();
        //分页查询聊天消息
        Page<ChatMsg> msgPage = new Page<>(pageNum, pageSize);
        IPage<ChatMsg> chatMsgPage = this.page(
                msgPage,
                new LambdaQueryWrapper<ChatMsg>()
                        .eq(ChatMsg::getSessionId, sessionId)
                        .eq(ChatMsg::getIsDeleted, 0) // 未删除的消息
                        .eq(ChatMsg::getType, 1)
                        .orderByDesc(ChatMsg::getSendTime) // 降序排列
        );
        // 4. 转换为VO（数据库实体 → 前端响应实体）
        IPage<ChatMessageVO> voPage = chatMsgPage.convert(this::convertToVO);

        //标记当前用户接收的消息为“已读”
        markMessagesAsRead(sessionId, senderId,1);

        return ResponseDTO.success(voPage);
    }
    @Override
    public ResponseDTO<String> sendShopMessage(Long senderId, ChatMessageForm chatMsg) {
        if(senderId==null){
            return ResponseDTO.fail("用户未登录");
        }
        Long receiverId = chatMsg.getReceiverId();
        if(receiverId==null){
            return ResponseDTO.fail("接收者ID不能为空");
        }
        String content = chatMsg.getContent();
        MultipartFile image = chatMsg.getImage();
        MultipartFile video = chatMsg.getVideo();
        boolean hasContent = (content != null && !content.trim().isEmpty())
                || (image != null && !image.isEmpty())
                || (video != null && !video.isEmpty());
        if(!hasContent){
            return ResponseDTO.fail("消息内容不能为空");
        }
        User sender = userMapper.selectById(senderId);
        if (sender == null) {
            return ResponseDTO.fail("发送者不存在");
        }
        String senderUsername = sender.getUsername();
        String senderAvatar = sender.getAvatar();

        //处理会话：查询或创建会话
        // 会话的user1_id和user2_id要按“小ID在前、大ID在后”存储（避免重复会话）
        Long user1Id = Math.min(senderId, receiverId);
        Long user2Id = Math.max(senderId, receiverId);
        ChatSession session = chatSessionMapper.selectOne(
                Wrappers.lambdaQuery(ChatSession.class)
                        .eq(ChatSession::getUser1Id, user1Id)
                        .eq(ChatSession::getUser2Id, user2Id)
                        .eq(ChatSession::getType, 2)
        );
        // 若会话不存在，则创建新会话
        if (session == null) {
            session = new ChatSession();
            session.setUser1Id(user1Id);
            session.setUser2Id(user2Id);
            session.setIsDeleted(0);
            session.setType(2);
            chatSessionMapper.insert(session);
        }
        Long sessionId = session.getSessionId();
        ChatMsg chatMsgEntity = new ChatMsg();
        chatMsgEntity.setSessionId(sessionId);
        chatMsgEntity.setSenderId(senderId);
        chatMsgEntity.setSenderUsername(senderUsername);
        chatMsgEntity.setSenderAvatar(senderAvatar);
        chatMsgEntity.setReceiverId(receiverId);
        chatMsgEntity.setType(2);
        if(content!=null){
            chatMsgEntity.setContent(chatMsg.getContent());
        }
        if(image != null && !image.isEmpty()){
            if(!minIoService.isAllowedFile(image, "picture")){
                return ResponseDTO.fail("图片格式错误");
            }
            if (image.getSize() > SystemConstant.MAX_PICTURE_SIZE) {
                return ResponseDTO.fail("文件大小超出限制");
            }
            try {
                String uploadUrl = minIoService.uploadFile(image);
                chatMsgEntity.setImage(uploadUrl);
            } catch (Exception e) {
                logger.error("文件上传失败: {}", image.getOriginalFilename(), e);
                return ResponseDTO.fail(image.getOriginalFilename() + "上传失败");
            }
        }
        if(video != null && !video.isEmpty()){
            if(!minIoService.isAllowedFile(video, "video")){
                return ResponseDTO.fail("视频格式错误");
            }
            if (video.getSize() > SystemConstant.MAX_VIDEO_SIZE) {
                return ResponseDTO.fail("文件大小超出限制");
            }
            try {
                String uploadUrl = minIoService.uploadFile(video);
                chatMsgEntity.setVideo(uploadUrl);
            } catch (Exception e) {
                logger.error("文件上传失败: {}", video.getOriginalFilename(), e);
                return ResponseDTO.fail(video.getOriginalFilename() + "上传失败");
            }
        }
        chatMsgEntity.setIsRead(0);
        chatMsgEntity.setSendTime(LocalDateTime.now());
        chatMsgEntity.setIsDeleted(0);
        this.save(chatMsgEntity);
        //更新会话的“最后一条消息”和“未读计数”
        ChatSession updateSession = new ChatSession();
        updateSession.setSessionId(sessionId);
        // 最后一条消息内容
        String lastMsgContent =null;
        if (content != null && !content.trim().isEmpty()) {
            lastMsgContent = content;
// 2. 再判断图片是否有效（有实际文件）
        } else if (image != null && !image.isEmpty()) {
            lastMsgContent = "[图片]";
// 3. 最后判断视频是否有效（有实际文件）
        } else if (video != null && !video.isEmpty()) {
            lastMsgContent = "[视频]";
        }
        updateSession.setLastMsgContent(lastMsgContent);
        updateSession.setLastMsgTime(LocalDateTime.now());
        chatSessionMapper.updateById(updateSession);

        WebSocketMessage webSocketMessage = new WebSocketMessage(
                senderId, senderUsername, senderAvatar, receiverId,
                content, chatMsgEntity.getImage(), chatMsgEntity.getVideo()
        );
        //序列化为 JSON 并推送
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            String json = objectMapper.writeValueAsString(webSocketMessage);
            MyWebSocketHandler.sendMessageToUser(receiverId, json);
        } catch (Exception e) {
            return ResponseDTO.fail("消息推送失败");
        }
        //返回成功
        return ResponseDTO.success("消息发送成功");

    }

    @Override
    public ResponseDTO<IPage<ChatMessageVO>> getShopChatMsg(Long senderId, Long receiverId, Integer pageNum, Integer pageSize) {
        if(senderId.equals(receiverId)){
            return ResponseDTO.fail("不能查看自己与自己的聊天记录");
        }
        //查询会话ID（按user1Id小、user2Id大的规则匹配）
        Long user1Id = Math.min(senderId, receiverId);
        Long user2Id = Math.max(senderId, receiverId);
        ChatSession session = chatSessionMapper.selectOne(
                new LambdaQueryWrapper<ChatSession>()
                        .eq(ChatSession::getUser1Id, user1Id)
                        .eq(ChatSession::getUser2Id, user2Id)
                        .eq(ChatSession::getIsDeleted, 0) // 未删除的会话
                        .eq(ChatSession::getType, 2)
        );
        if (session == null) {
            // 没有会话，返回空分页
            Page<ChatMessageVO> emptyPage = new Page<>(pageNum, pageSize);
            emptyPage.setTotal(0);
            return ResponseDTO.success(emptyPage);
        }
        Long sessionId = session.getSessionId();
        //分页查询聊天消息
        Page<ChatMsg> msgPage = new Page<>(pageNum, pageSize);
        IPage<ChatMsg> chatMsgPage = this.page(
                msgPage,
                new LambdaQueryWrapper<ChatMsg>()
                        .eq(ChatMsg::getSessionId, sessionId)
                        .eq(ChatMsg::getIsDeleted, 0) // 未删除的消息
                        .eq(ChatMsg::getType, 2)
                        .orderByDesc(ChatMsg::getSendTime) // 降序排列
        );
        // 4. 转换为VO（数据库实体 → 前端响应实体）
        IPage<ChatMessageVO> voPage = chatMsgPage.convert(this::convertToVO);

        //标记当前用户接收的消息为“已读”
        markMessagesAsRead(sessionId, senderId,2);

        return ResponseDTO.success(voPage);
    }
    private ChatMessageVO convertToVO(ChatMsg chatMsg) {
        ChatMessageVO vo = new ChatMessageVO();
        BeanUtils.copyProperties(chatMsg, vo);

        // 先判断是否是商品消息
        if (chatMsg.getShopTitle() != null) {
            vo.setMsgType("product");
        } else if (chatMsg.getServiceTitle() != null) {
            vo.setMsgType("service");
        }
        // 再判断普通消息类型
        else if (chatMsg.getContent() != null && !chatMsg.getContent().trim().isEmpty()) {
            vo.setMsgType("text");
        } else if (chatMsg.getImage() != null && !chatMsg.getImage().isEmpty()) {
            vo.setMsgType("image");
        } else if (chatMsg.getVideo() != null && !chatMsg.getVideo().isEmpty()) {
            vo.setMsgType("video");
        } else {
            vo.setMsgType("unknown");
        }
        return vo;
    }
    private void markMessagesAsRead(Long sessionId, Long senderId,Integer type) {
        LambdaQueryWrapper<ChatMsg> updateWrapper = new LambdaQueryWrapper<ChatMsg>()
                .eq(ChatMsg::getSessionId, sessionId)
                .eq(ChatMsg::getReceiverId, senderId) // 自己是接收者
                .eq(ChatMsg::getIsRead, 0) // 未读状态
                .eq(ChatMsg::getType, type); // 未读状态
        ChatMsg updateMsg = new ChatMsg();
        updateMsg.setIsRead(1); // 标记为已读
        this.update(updateMsg, updateWrapper);
    }
    @Override
    public ResponseDTO<IPage<Map<String, Object>>> getShopList(Long userId, Integer pageNum, Integer pageSize) {

        Page<ChatSession> page = new Page<>(pageNum, pageSize);
        // 查询当前用户参与的电商聊天会话（type=2，未删除）
        LambdaQueryWrapper<ChatSession> wrapper = Wrappers.lambdaQuery(ChatSession.class)
                .eq(ChatSession::getType, 2)
                .eq(ChatSession::getIsDeleted, 0)
                .and(w -> w.eq(ChatSession::getUser1Id, userId).or().eq(ChatSession::getUser2Id, userId))
                .orderByDesc(ChatSession::getLastMsgTime);

        IPage<ChatSession> sessionPage = chatSessionMapper.selectPage(page, wrapper);

        // 转换为 Map 格式返回
        IPage<Map<String, Object>> voPage = sessionPage.convert(session -> {
            Map<String, Object> map = new HashMap<>();
            // 确定店铺/对方用户ID
            Long shopUserId = session.getUser1Id().equals(userId) ? session.getUser2Id() : session.getUser1Id();

            // 查询店铺信息
            ShopEntity shop = shopMapper.selectOne(Wrappers.lambdaQuery(ShopEntity.class)
                    .eq(ShopEntity::getUserId, shopUserId)
                    .eq(ShopEntity::getIsDeleted, 0));

            // 封装店铺/用户信息
            if (shop != null) {
                map.put("shopId", shop.getId());
                map.put("shopName", shop.getShopName());
                map.put("shopAvatar", shop.getShopAvatar());
                map.put("userId", shopUserId);
            } else {
                // 店铺不存在则查询普通用户信息
                map.put("userId", shopUserId);
                User user = userMapper.selectOne(Wrappers.lambdaQuery(User.class).eq(User::getId, shopUserId));
                map.put("userName", user != null ? user.getUsername() : "未知用户");
                map.put("userAvatar", user != null ? user.getAvatar() : "");
            }

            // 封装会话基础信息
            map.put("lastMsgContent", session.getLastMsgContent());
            map.put("lastMsgTime", session.getLastMsgTime());

            // 未读消息数
            Integer unread = Math.toIntExact(chatMsgMapper.selectCount(Wrappers.lambdaQuery(ChatMsg.class)
                    .eq(ChatMsg::getSessionId, session.getSessionId())
                    .eq(ChatMsg::getReceiverId, userId)
                    .eq(ChatMsg::getIsRead, 0)
                    .eq(ChatMsg::getType, 2)));
            map.put("unreadCount", unread);

            return map;
        });

        return ResponseDTO.success(voPage);
    }

    @Override
    public ResponseDTO<IPage<ShopProductsVO>> getShopProducts(Long shopId, Integer pageNum, Integer pageSize) {
        // 1. 校验参数
        if (shopId == null) {
            return ResponseDTO.fail("店铺ID不能为空");
        }

        // 2. 分页对象
        Page<ProductEntity> page = new Page<>(pageNum, pageSize);

        // 3. 查询条件：该店铺下 未删除、已上架的商品
        LambdaQueryWrapper<ProductEntity> wrapper = Wrappers.lambdaQuery(ProductEntity.class)
                .eq(ProductEntity::getShopId, shopId)       // 只查当前店铺
                .eq(ProductEntity::getIsDeleted, 0)          // 未删除
                .eq(ProductEntity::getStatus, 1)             // 已上架（status=1表示上架）
                .orderByDesc(ProductEntity::getPublishTime); // 按上架时间倒序

        // 4. 分页查询商品
        IPage<ProductEntity> productPage = productMapper.selectPage(page, wrapper);

        // 5. 转换为 ShopProductVO
        IPage<ShopProductsVO> voPage = productPage.convert(product -> {
            ShopProductsVO vo = new ShopProductsVO();
            vo.setId(String.valueOf(product.getId())); // 商品ID转String（和VO类型对齐）
            vo.setTitle(product.getTitle());
            vo.setCurrentPrice(product.getCurrentPrice()); // BigDecimal转Double
            vo.setSales(product.getSales());
            vo.setMainImage(product.getMainImage());
            return vo;
        });

        return ResponseDTO.success(voPage);
    }

    @Override
    public ResponseDTO<String> sendShopProductMessage(Long senderId, Long receiverId, Long productId) {
        if (senderId == null) {
            return ResponseDTO.fail("用户未登录");
        }
        if (receiverId == null) {
            return ResponseDTO.fail("接收者ID不能为空");
        }
        if (productId == null) {
            return ResponseDTO.fail("商品ID不能为空");
        }
        ProductEntity product = productMapper.selectById(productId);
        if (product == null||product.getIsDeleted() == 1) {
            return ResponseDTO.fail("商品不存在或已删除");
        }
        Long user1Id = Math.min(senderId, receiverId);
        Long user2Id = Math.max(senderId, receiverId);
        ChatSession session = chatSessionMapper.selectOne(
                Wrappers.lambdaQuery(ChatSession.class)
                        .eq(ChatSession::getUser1Id, user1Id)
                        .eq(ChatSession::getUser2Id, user2Id)
                        .eq(ChatSession::getType, 2));
        if (session == null) {
            session = new ChatSession();
            session.setUser1Id(user1Id);
            session.setUser2Id(user2Id);
            session.setIsDeleted(0);
            session.setType(2);
            chatSessionMapper.insert(session);
        }
        Long sessionId = session.getSessionId();
        User sender = userMapper.selectById(senderId);
        ChatMsg chatMsgEntity = new ChatMsg();
        chatMsgEntity.setSessionId(sessionId);
        chatMsgEntity.setSenderId(senderId);
        chatMsgEntity.setSenderUsername(sender.getUsername());
        chatMsgEntity.setSenderAvatar(sender.getAvatar());
        chatMsgEntity.setReceiverId(receiverId);
        chatMsgEntity.setType(2); // 电商聊天
        chatMsgEntity.setShopTitle(product.getTitle());
        chatMsgEntity.setShopPrice(product.getCurrentPrice());
        chatMsgEntity.setShopSales(product.getSales());
        chatMsgEntity.setShopMainImage(product.getMainImage());
        chatMsgEntity.setIsRead(0);
        chatMsgEntity.setSendTime(LocalDateTime.now());
        chatMsgEntity.setIsDeleted(0);
        this.save(chatMsgEntity);
        ChatSession updateSession = new ChatSession();
        updateSession.setSessionId(sessionId);
        updateSession.setLastMsgContent("[商品] " + product.getTitle());
        updateSession.setLastMsgTime(LocalDateTime.now());
        chatSessionMapper.updateById(updateSession);

        WebSocketShopMessage webSocketShopMessage = new WebSocketShopMessage(senderId,
                sender.getUsername(), sender.getAvatar(), receiverId, product.getTitle(),
                product.getCurrentPrice(), product.getSales(), product.getMainImage());

        ObjectMapper objectMapper = new ObjectMapper();
        try {
            String json = objectMapper.writeValueAsString(webSocketShopMessage);
            MyWebSocketHandler.sendMessageToUser(receiverId, json);
        } catch (Exception e) {
            logger.error("商品消息推送失败", e);
            return ResponseDTO.fail("消息推送失败");
        }
        return ResponseDTO.success("商品消息发送成功");
    }

    @Override
    public ResponseDTO<IPage<Map<String, Object>>> getFosterList(Long senderId, Integer pageNum, Integer pageSize) {
        Page<ChatSession> page = new Page<>(pageNum, pageSize);
        // 查询当前用户参与的寄养商家聊天会话（type=1，未删除）
        LambdaQueryWrapper<ChatSession> wrapper = Wrappers.lambdaQuery(ChatSession.class)
                .eq(ChatSession::getType, 1)
                .eq(ChatSession::getIsDeleted, 0)
                .and(w -> w.eq(ChatSession::getUser1Id, senderId).or().eq(ChatSession::getUser2Id, senderId))
                .orderByDesc(ChatSession::getLastMsgTime);

        IPage<ChatSession> sessionPage = chatSessionMapper.selectPage(page, wrapper);

        // 转换为 Map 格式返回
        IPage<Map<String, Object>> voPage = sessionPage.convert(session -> {
            Map<String, Object> map = new HashMap<>();
            // 确定寄养商家/对方用户ID
            Long fosterUserId = session.getUser1Id().equals(senderId) ? session.getUser2Id() : session.getUser1Id();

            // 查询寄养商家信息
            FosterProviderEntity fosterProvider = fosterProviderMapper.selectOne(Wrappers.lambdaQuery(FosterProviderEntity.class)
                    .eq(FosterProviderEntity::getCreateBy, fosterUserId));

            // 封装寄养商家/用户信息
            if (fosterProvider != null) {
                map.put("fosterProviderId", fosterProvider.getId());
                map.put("fosterProviderName", fosterProvider.getName());
                map.put("fosterProviderAvatar", fosterProvider.getCover());
                map.put("userId", fosterUserId);
            } else {
                // 寄养商家不存在则查询普通用户信息
                map.put("userId", fosterUserId);
                User user = userMapper.selectOne(Wrappers.lambdaQuery(User.class).eq(User::getId, fosterUserId));
                map.put("userName", user != null ? user.getUsername() : "未知用户");
                map.put("userAvatar", user != null ? user.getAvatar() : "");
            }

            // 封装会话基础信息
            map.put("lastMsgContent", session.getLastMsgContent());
            map.put("lastMsgTime", session.getLastMsgTime());

            // 未读消息数
            Integer unread = Math.toIntExact(chatMsgMapper.selectCount(Wrappers.lambdaQuery(ChatMsg.class)
                    .eq(ChatMsg::getSessionId, session.getSessionId())
                    .eq(ChatMsg::getReceiverId, senderId)
                    .eq(ChatMsg::getIsRead, 0)
                    .eq(ChatMsg::getType, 1)));
            map.put("unreadCount", unread);

            return map;
        });

        return ResponseDTO.success(voPage);
    }

    @Override
    public ResponseDTO<IPage<FosterServicesVO>> getFosterServices(Long fosterProviderId, Integer pageNum, Integer pageSize) {
        // 1. 校验参数
        if (fosterProviderId == null) {
            return ResponseDTO.fail("寄养商家ID不能为空");
        }

        // 2. 分页对象
        Page<FosterServices> page = new Page<>(pageNum, pageSize);

        // 3. 查询条件：该寄养商家下 未删除、已上架的服务
        LambdaQueryWrapper<FosterServices> wrapper = Wrappers.lambdaQuery(FosterServices.class)
                .eq(FosterServices::getProviderId, fosterProviderId)       // 只查当前店铺
                .eq(FosterServices::getStatus, 1)             // 已上架（status=1表示上架）
                .orderByDesc(FosterServices::getCreateTime); // 按创建时间倒序

        // 4. 分页查询商品
        IPage<FosterServices> productPage = fosterServicesMapper.selectPage(page, wrapper);

        // 5. 转换为 FosterServicesVO
        IPage<FosterServicesVO> voPage = productPage.convert(fosterServices -> {
            FosterServicesVO vo = new FosterServicesVO();
            vo.setId(fosterServices.getId());
            vo.setTitle(fosterServices.getTitle());
            vo.setDescription(fosterServices.getDescription());
            vo.setServiceType(fosterServices.getServiceType());
            vo.setBasePrice(fosterServices.getBasePrice()); // BigDecimal转Double
            vo.setPetTypes(fosterServices.getPetTypes());
            return vo;
        });
        return ResponseDTO.success(voPage);
    }

    @Override
    public ResponseDTO<String> sendFosterServiceMessage(Long senderId, Long receiverId, Long fosterServiceId) {
        if (senderId == null) {
            return ResponseDTO.fail("用户未登录");
        }
        if (receiverId == null) {
            return ResponseDTO.fail("接收者ID不能为空");
        }
        if (fosterServiceId == null) {
            return ResponseDTO.fail("寄养服务ID不能为空");
        }
        FosterServices fosterServices = fosterServicesMapper.selectById(fosterServiceId);
        if (fosterServices == null||fosterServices.getStatus() == 0) {
            return ResponseDTO.fail("服务不存在或已下架");
        }
        Long user1Id = Math.min(senderId, receiverId);
        Long user2Id = Math.max(senderId, receiverId);
        ChatSession session = chatSessionMapper.selectOne(
                Wrappers.lambdaQuery(ChatSession.class)
                        .eq(ChatSession::getUser1Id, user1Id)
                        .eq(ChatSession::getUser2Id, user2Id)
                        .eq(ChatSession::getType, 1));
        if (session == null) {
            session = new ChatSession();
            session.setUser1Id(user1Id);
            session.setUser2Id(user2Id);
            session.setIsDeleted(0);
            session.setType(1);
            chatSessionMapper.insert(session);
        }
        Long sessionId = session.getSessionId();
        User sender = userMapper.selectById(senderId);
        ChatMsg chatMsgEntity = new ChatMsg();
        chatMsgEntity.setSessionId(sessionId);
        chatMsgEntity.setSenderId(senderId);
        chatMsgEntity.setSenderUsername(sender.getUsername());
        chatMsgEntity.setSenderAvatar(sender.getAvatar());
        chatMsgEntity.setReceiverId(receiverId);
        chatMsgEntity.setType(1); // 寄养服务聊天
        chatMsgEntity.setServiceTitle(fosterServices.getTitle());
        chatMsgEntity.setServiceDescription(fosterServices.getDescription());
        chatMsgEntity.setServiceType(fosterServices.getServiceType());
        chatMsgEntity.setServicePrice(fosterServices.getBasePrice());
        chatMsgEntity.setServicePetType(fosterServices.getPetTypes());
        chatMsgEntity.setIsRead(0);
        chatMsgEntity.setSendTime(LocalDateTime.now());
        chatMsgEntity.setIsDeleted(0);
        this.save(chatMsgEntity);
        ChatSession updateSession = new ChatSession();
        updateSession.setSessionId(sessionId);
        updateSession.setLastMsgContent("[寄养服务] " + fosterServices.getTitle());
        updateSession.setLastMsgTime(LocalDateTime.now());
        chatSessionMapper.updateById(updateSession);

        WebSocketFosterMessage webSocketFosterMessage = new WebSocketFosterMessage(senderId,
                sender.getUsername(), sender.getAvatar(), receiverId, fosterServices.getTitle(),
                fosterServices.getDescription(), fosterServices.getServiceType(), fosterServices.getBasePrice(), fosterServices.getPetTypes());

        ObjectMapper objectMapper = new ObjectMapper();
        try {
            String json = objectMapper.writeValueAsString(webSocketFosterMessage);
            MyWebSocketHandler.sendMessageToUser(receiverId, json);
        } catch (Exception e) {
            logger.error("寄养服务消息推送失败", e);
            return ResponseDTO.fail("消息推送失败");
        }
        return ResponseDTO.success("寄养服务消息发送成功");
    }

    @Override
    public ResponseDTO<ShopInformationVO> getShopInformation(Long shopUserId) {
        if (shopUserId == null) {
            return ResponseDTO.fail("id不能为空");
        }
        LambdaQueryWrapper<ShopEntity> wrapper = Wrappers.lambdaQuery(ShopEntity.class);
        wrapper.eq(ShopEntity::getUserId, shopUserId);
        ShopEntity shopEntity = shopMapper.selectOne(wrapper);
        if (shopEntity == null) {
            return ResponseDTO.fail("店铺不存在");
        }
        ShopInformationVO shopInformationVO = new ShopInformationVO();
        shopInformationVO.setShopId(shopEntity.getId());
        shopInformationVO.setShopName(shopEntity.getShopName());
        shopInformationVO.setShopAvatar(shopEntity.getShopAvatar());
        return ResponseDTO.success(shopInformationVO);
    }

    @Override
    public ResponseDTO<FosterInformationVO> getFosterInformation(Long fosterUserId) {
        if (fosterUserId == null) {
            return ResponseDTO.fail("id不能为空");
        }
        LambdaQueryWrapper<FosterProviderEntity> wrapper = Wrappers.lambdaQuery(FosterProviderEntity.class);
        wrapper.eq(FosterProviderEntity::getCreateBy, fosterUserId);
        FosterProviderEntity fosterProviderEntity = fosterProviderMapper.selectOne(wrapper);
        if (fosterProviderEntity == null) {
            return ResponseDTO.fail("寄养商家不存在");
        }
        FosterInformationVO fosterInformationVO = new FosterInformationVO();
        fosterInformationVO.setFosterProviderId(fosterProviderEntity.getId());
        fosterInformationVO.setFosterProviderName(fosterProviderEntity.getName());
        fosterInformationVO.setFosterProviderAvatar(fosterProviderEntity.getCover());
        return ResponseDTO.success(fosterInformationVO);
    }


}
