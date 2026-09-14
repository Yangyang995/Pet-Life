package com.petlife.base.message.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.base.message.config.MessageExpirationConfig;
import com.petlife.base.message.domain.entity.SseMessage;
import com.petlife.base.message.domain.form.MessageQueryForm;
import com.petlife.base.message.domain.form.MessageSendForm;
import com.petlife.base.message.domain.vo.MessageVO;
import com.petlife.base.message.manager.SseEmitterManager;
import com.petlife.base.message.mapper.SseMessageMapper;
import com.petlife.base.message.service.ISseMessageService;
import com.petlife.life.front.module.user.domain.vo.UserVO;
import com.petlife.life.front.module.user.mapper.UserMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.RedisSystemException;
import org.springframework.data.redis.connection.RedisStringCommands;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.types.Expiration;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static com.petlife.base.common.code.MessageErrorCode.*;
import static com.petlife.base.common.code.UserErrorCode.*;
import static com.petlife.base.message.constant.In_siteMessageConstant.OFFICIAL_NAME;
import static com.petlife.base.message.constant.MessageRedisConstant.*;
import static java.time.LocalDateTime.now;

/**
 * <p>
 * MessageServiceImpl
 * </p>
 *
 * @author han
 * @since 2025/11/27
 */
@Service
@Slf4j
public class SseMessageServiceImpl extends ServiceImpl<SseMessageMapper, SseMessage> implements ISseMessageService {

    @Resource
    private SseMessageMapper messageMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private ObjectMapper objectMapper;
    @Resource
    private SseEmitterManager sseEmitterManager;


    /*
    * 发送站内消息(单播)
    * */
    @Override
    @Transactional
    public ResponseDTO<String> sendMessage(MessageSendForm messageSendForm) {
            UserVO user = UserHolder.getUser();
            if(user == null){
                return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
            }
            SseMessage message = new SseMessage();
            Long roleId = userMapper.getRoleIdByUserId(messageSendForm.getReceiverId());
            message.setMessageType(messageSendForm.getMessageType())
                   .setSendType(0)
                   .setRoleId(roleId)
                   .setReceiverId(messageSendForm.getReceiverId())
                   .setMessageTitle(messageSendForm.getMessageTitle())
                   .setMessageContent(messageSendForm.getMessageContent())
                   .setSenderId(user.getId())
                   .setSenderName(OFFICIAL_NAME)
                   .setPriority(messageSendForm.getPriority() != null ? messageSendForm.getPriority() : 0)  // 默认优先级为0
                   .setAttachment(messageSendForm.getAttachment())
                   .setDataId(messageSendForm.getDataId())  //其他的数据id
                   .setSendTime(now());
        //保存到数据库
        int isInsert = messageMapper.insert(message);
        if(isInsert != 1){
            return ResponseDTO.error(MESSAGE_SEND_FAILED,MESSAGE_SEND_FAILED.getMsg());
        }

   try{
       //获取消息的过期时间
       int expireDays = MessageExpirationConfig.getMessageExpireDays(message.getMessageType(),message.getPriority());

       //存储到redis中，设置过期时间
       String unicastMessageKey = UNICAST_MESSAGE_KEY + message.getMessageId();
       if(expireDays == -1){
           //永久消息
           stringRedisTemplate.opsForValue().set(unicastMessageKey, objectMapper.writeValueAsString(message));
       }else {
           //临时消息
           stringRedisTemplate.opsForValue().set(unicastMessageKey, objectMapper.writeValueAsString(message), expireDays, TimeUnit.DAYS);
       }

       //将消息id添加到用户消息队列
       String userQueueKey = USER_MESSAGE_QUEUE_KEY + message.getReceiverId();
       stringRedisTemplate.opsForList().leftPush(userQueueKey,message.getMessageId().toString());
       if (expireDays == -1) {
           // 永久消息队列：不设置过期时间
           // 队列本身不设置过期时间，但需要定期清理无效消息
           // 可以使用Redis的过期策略，例如设置过期时间为30天
           stringRedisTemplate.expire(userQueueKey, 30, TimeUnit.DAYS);
       } else {
           //临时消息队列：设置过期时间（比消息详情稍长，确保一致性）
           stringRedisTemplate.expire(userQueueKey, expireDays + 1, TimeUnit.DAYS);
       }

       //记录发送时间用于撤回判断(10分钟撤回时限)
       String recallKey = MESSAGE_RECALL_KEY + message.getSenderId() + ":" + message.getMessageId();
       stringRedisTemplate.opsForValue().set(recallKey,message.getMessageId().toString(),10,TimeUnit.MINUTES);

       //通过SSE实时推送消息
       if(sseEmitterManager != null){
           MessageVO messageVO = convertToMessageVO(message);
           sseEmitterManager.sendMessageToUser(message.getReceiverId(),messageVO);
       }

   } catch (Exception e){
       log.error("Redis消息处理失败", e);  //Redis操作失败不影响消息发送，只记录日志
   }
        return ResponseDTO.ok("消息发送给用户:" + messageSendForm.getReceiverId() + "成功");
    }

    /*
     * 发送广播消息  TODO 增加广播消息唯一id 配合撤回功能
     * */
    @Override
    @Transactional
    public ResponseDTO<String> sendBroadcastMessage(MessageSendForm messageSendForm) {
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        try {
            //获取所有普通用户的id，包括离线普通用户id
            List<Long> allUserIds = userMapper.getAllUserIds();
            if (allUserIds.isEmpty()) {
                return ResponseDTO.ok("暂无用户接收广播消息");
            }

            //获取在线用户id
            Set<Long> onlineUserIds = sseEmitterManager.getOnlineUserIds();

            //构建消息对象
            SseMessage message = new SseMessage();
            // 校验dataId 和 attachment
            if(messageSendForm.getDataId() == null && messageSendForm.getDataId().trim().isEmpty()){
                message.setDataId(null);
            }
            if(messageSendForm.getAttachment() == null && messageSendForm.getAttachment().trim().isEmpty()) {
                message.setAttachment(null);
            }

            message.setMessageType(messageSendForm.getMessageType())
                    .setSendType(1)
                    .setMessageTitle(messageSendForm.getMessageTitle())
                    .setMessageContent(messageSendForm.getMessageContent())
                    .setSenderId(user.getId())
                    .setSenderName(OFFICIAL_NAME)
                    .setPriority(messageSendForm.getPriority() != null ? messageSendForm.getPriority() : 1) //广播消息优先级更高
                    .setAttachment(messageSendForm.getAttachment())
                    .setDataId(messageSendForm.getDataId())
                    .setSendTime(now());

            //仅保留离线/未上线用户（核心优化点）
            List<Long> offlineUserIds = allUserIds.stream()
                    .filter(userId -> !onlineUserIds.contains(userId))
                    .toList();

            //获取消息的过期时间
            int expireDays = MessageExpirationConfig.getMessageExpireDays(message.getMessageType(), message.getPriority());

            //使用Redis Pipeline批量处理离线用户的消息存储
            int offlineUserCount = offlineUserIds.size();
            if (offlineUserCount > 0) {
                //准备批量插入的消息列表
                List<SseMessage> batchMsgList = new ArrayList<>();
                Map<Long, Long> userIdToRoleIdMap = new HashMap<>();

                //批量获取用户角色ID，减少数据库查询
                List<Map<String, Object>> userRoleList = userMapper.getUserRolesByIds(offlineUserIds);

                //构建用户ID到角色ID的映射
                for (Map<String, Object> userRole : userRoleList) {
                    Long userId = ((Number) userRole.get("userId")).longValue();
                    Long roleId = userRole.get("roleId") != null ?
                            ((Number) userRole.get("roleId")).longValue() : null;
                    userIdToRoleIdMap.put(userId, roleId);
                }
                for (Long userId : offlineUserIds) {
                    //构建用户专属消息
                    SseMessage userMessage = new SseMessage();
                    BeanUtils.copyProperties(message, userMessage);
                    userMessage.setReceiverId(userId);
                    userMessage.setRoleId(userIdToRoleIdMap.get(userId));

                    batchMsgList.add(userMessage);
                }
                //批量插入数据库
                int batchedInsert = messageMapper.batchInsert(batchMsgList);
                if (batchedInsert != batchMsgList.size()) {
                    log.warn("批量插入消息数量不一致，期望:{}，实际:{}", batchMsgList.size(), batchedInsert);
                    return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
                }

                //使用Redis管道处理缓存和队列
                if (!batchMsgList.isEmpty()) {
                    List<Object> redisResults = stringRedisTemplate.executePipelined((RedisCallback<Object>) connection -> {
                        for (SseMessage userMessage : batchMsgList) {
                            try {
                                String messageKey = BROADCAST_MESSAGE_KEY + userMessage.getMessageId();

                                //根据过期时间设置存储策略
                                if (expireDays == -1) {
                                    // 永久消息：不设置过期时间
                                    connection.stringCommands().set(
                                            messageKey.getBytes(),
                                            objectMapper.writeValueAsString(userMessage).getBytes(),
                                            Expiration.from(30, TimeUnit.DAYS),
                                            RedisStringCommands.SetOption.UPSERT
                                    );
                                } else {
                                    //临时消息：设置过期时间
                                    connection.stringCommands().set(
                                            messageKey.getBytes(),
                                            objectMapper.writeValueAsString(userMessage).getBytes(),
                                            Expiration.from(expireDays, TimeUnit.DAYS),
                                            RedisStringCommands.SetOption.UPSERT
                                    );
                                }

                                //添加到用户队列
                                String userQueueKey = USER_MESSAGE_QUEUE_KEY + userMessage.getReceiverId();
                                connection.listCommands().lPush(userQueueKey.getBytes(),
                                        userMessage.getMessageId().toString().getBytes()
                                );
                                // 设置队列过期时间
                                if (expireDays == -1) {
                                    // 永久消息队列：不设置过期时间
                                    // 但需要定期清理无效消息
                                    connection.expire(userQueueKey.getBytes(), 30 * 24 * 60 * 60);
                                } else {
                                    // 临时消息队列：设置过期时间（比消息详情稍长）
                                    connection.expire(userQueueKey.getBytes(), (long) (expireDays + 1) * 24 * 60 * 60);
                                }

                                //记录撤回信息：存储发送时间戳或固定标记
                                String recallKey = MESSAGE_RECALL_KEY + user.getId() + ":" + userMessage.getMessageId();
                                String recallValue = String.valueOf(System.currentTimeMillis()); //或存储消息摘要
                                connection.stringCommands().set(
                                        recallKey.getBytes(),
                                        recallValue.getBytes(),
                                        Expiration.from(10, TimeUnit.MINUTES),
                                        RedisStringCommands.SetOption.UPSERT
                                );
                            } catch (JsonProcessingException e) {
                                log.error("消息序列化失败", e);
                            }
                        }
                        return null;
                    });
                //记录Redis管道执行结果
                log.debug("Redis管道处理完成，处理消息数量:{}，管道结果数量:{}",
                        batchMsgList.size(), redisResults.size());
            }
        }
            //实时推送在线用户
                MessageVO messageVO = convertToMessageVO(message);
                sseEmitterManager.broadcastMessage(messageVO);

            return ResponseDTO.ok(
                    "广播消息发送成功，在线用户" + onlineUserIds.size() + "人（实时推送），离线用户" + offlineUserCount + "人（已存库）"
            );
        } catch (Exception e) {
            log.error("发送广播消息失败", e);
            // 记录更详细的错误信息
            if (e instanceof DataAccessException) {
                return ResponseDTO.fail("数据库操作失败: " + e.getMessage());
            } else if (e instanceof RedisSystemException) {
                return ResponseDTO.fail("缓存操作失败: " + e.getMessage());
            }
            return ResponseDTO.error(SEND_BROADCAST_MESSAGE_FAILED, SEND_BROADCAST_MESSAGE_FAILED.getMsg());
        }
    }

    /*
    * 分页获取我的消息
    * */
    @Override
    @Transactional
    public ResponseDTO<PageResult<MessageVO>> getMyMessage(MessageQueryForm queryForm) {
           //获取登录用户信息
           UserVO user = UserHolder.getUser();
           if(user == null){
               return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
           }
           Long userId = user.getId();

        //尝试从缓存获取
        try {
            String cacheKey = MESSAGE_QUEUE_KEY + userId + ":" + queryForm.getCurrent() + ":" + queryForm.getPageSize();
            String cachedData = stringRedisTemplate.opsForValue().get(cacheKey);
            if (cachedData != null) {
                PageResult<MessageVO> cachedResult = objectMapper.readValue(cachedData, new TypeReference<PageResult<MessageVO>>() {});
                return ResponseDTO.ok(cachedResult);
            }
        } catch (Exception e) {
            log.error("获取缓存失败", e);
        }

        //缓存未命中，从数据库查询
           Page<SseMessage> page = new Page<>(queryForm.getCurrent(),queryForm.getPageSize());
           //分页查询
          QueryWrapper<SseMessage> wrapper = new QueryWrapper<>();
          wrapper.eq("receiver_id",userId);
          wrapper.eq("is_deleted",0);
          wrapper.eq("status",1);
          if(queryForm.getMessageTitle() != null && !queryForm.getMessageTitle().isEmpty()){
              wrapper.like("message_title",queryForm.getMessageTitle());
          }
          if(queryForm.getMessageContent() != null && !queryForm.getMessageContent().isEmpty()){
              wrapper.like("message_content",queryForm.getMessageContent());
          }
          if(queryForm.getMessageType()!= null) {
              wrapper.eq("message_type", queryForm.getMessageType());
          }
          if(queryForm.getIsRead() != null){
              wrapper.eq("is_read",queryForm.getIsRead());
          }
          if(queryForm.getSendTime() != null){
              wrapper.gt("send_time",queryForm.getSendTime());
          }
          wrapper.orderByDesc("send_time");

           IPage<SseMessage> sseMessagePage = this.page(page, wrapper);

           //转换为MessageVO
           IPage<MessageVO> resultPage = new Page<>();
           resultPage.setCurrent(sseMessagePage.getCurrent());
           resultPage.setSize(sseMessagePage.getSize());
           resultPage.setTotal(sseMessagePage.getTotal());
           resultPage.setPages(sseMessagePage.getPages());

           // 转换实体列表为VO列表
        List<MessageVO> messageVOList = sseMessagePage.getRecords().stream()
                      .map(this::convertToMessageVO)
                      .collect(java.util.stream.Collectors.toList());

        resultPage.setRecords(messageVOList);

        PageResult<MessageVO> pageResult = PageResult.of(
                resultPage.getCurrent(),
                resultPage.getSize(),
                resultPage.getTotal(),
                resultPage.getPages(),
                resultPage.getRecords());
// 缓存结果
        try {
            String cacheKey = MESSAGE_QUEUE_KEY + userId + ":" + queryForm.getCurrent() + ":" + queryForm.getPageSize();
            stringRedisTemplate.opsForValue().set(cacheKey, objectMapper.writeValueAsString(pageResult), 5, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.error("缓存结果失败", e);
        }
        
        return ResponseDTO.ok(pageResult);
    }

    /*
    * 将SseMessage实体转换为MessageVO对象
    * */
    private MessageVO convertToMessageVO(SseMessage message) {
        MessageVO messageVO = new MessageVO();
        messageVO.setMessageId(message.getMessageId())
                 .setMessageTitle(message.getMessageTitle())
                 .setMessageContent(message.getMessageContent())
                 .setMessageType(message.getMessageType())
                 .setSenderId(message.getSenderId())
                 .setSenderName(message.getSenderName())
                 .setAttachment(message.getAttachment())
                 .setSendTime(message.getSendTime())
                 .setIsRead(message.getIsRead())
                 .setReadTime(message.getReadTime());
        return messageVO;
    }

    /*
    * 标记消息为已读
    * */
    @Override
    @Transactional
    public ResponseDTO<String> markAsRead(String messageId) {
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        //查询消息是否存在
        SseMessage message = messageMapper.selectById(messageId);
        if(message == null){
            return ResponseDTO.error(MESSAGE_NOT_EXIST,MESSAGE_NOT_EXIST.getMsg());
        }
        //判断消息是否属于当前用户
        if(!message.getReceiverId().equals(user.getId())){
            return ResponseDTO.error(GET_USER_MESSAGES_FAILED,GET_USER_MESSAGES_FAILED.getMsg());
        }
        //判断消息是否已读
        if(message.getIsRead() == 1){
            return ResponseDTO.error(MESSAGE_HAS_BEEN_READ,MESSAGE_HAS_BEEN_READ.getMsg());
        }
        //更新消息状态
        message.setIsRead(1);
        message.setReadTime(now());
        int isRead = messageMapper.updateById(message);
        if(isRead == 0){
            return ResponseDTO.error(MARK_AS_READ_FAILED,MARK_AS_READ_FAILED.getMsg());
        }

        // 清理缓存
        try {
            UserVO userVo = UserHolder.getUser();
            if (userVo != null) {
                // 清理未读消息数量缓存
                stringRedisTemplate.delete(UNREAD_MESSAGE_COUNT_KEY + user.getId());
                // 清理消息列表缓存
                Set<String> keys = stringRedisTemplate.keys(MESSAGE_QUEUE_KEY + user.getId() + ":*");
                if (!keys.isEmpty()) {
                    stringRedisTemplate.delete(keys);
                }
            }
        } catch (Exception e) {
            log.error("清理缓存失败", e);
        }


        return ResponseDTO.ok("消息已读");
    }

    /*
    * 获取未读消息数量
    * */
    @Override
    @Transactional
    public ResponseDTO<Integer> getUnreadCount() {
        UserVO userVO = UserHolder.getUser();
        if(userVO == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        Long userId = userVO.getId();
        try {
             int count = messageMapper.getUnreadMessageCount(userId);
             return ResponseDTO.success("未读消息数量",count);
        } catch (Exception e) {
            log.error("获取未读消息数量失败", e);
            return ResponseDTO.error(GET_UNREAD_COUNT_FAILED,GET_UNREAD_COUNT_FAILED.getMsg());
        }
    }

    /*
    * 标记所有消息为已读
    * */
    @Override
    @Transactional
    public ResponseDTO<String> markAllAsRead() {
        UserVO userVO = UserHolder.getUser();
        if(userVO == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        Long userId = userVO.getId();
        try {
            //更新数据库中用户的所有未读消息状态
            messageMapper.markAllAsReadByReceiverId(userId);
            return ResponseDTO.ok("已读所有消息");
        } catch (Exception e) {
            return ResponseDTO.error(MARK_ALL_AS_READ_FAILED, MARK_ALL_AS_READ_FAILED.getMsg());
        }
    }

    /*
    * 用户删除消息
    * */
    @Override
    @Transactional
    public ResponseDTO<String> deleteMessage(String messageId) {
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        SseMessage message = messageMapper.selectById(messageId);
        if(message == null){
            return ResponseDTO.error(MESSAGE_NOT_EXIST,MESSAGE_NOT_EXIST.getMsg());
        }
        if(!message.getReceiverId().equals(user.getId())){
            return ResponseDTO.error(GET_USER_MESSAGES_FAILED,GET_USER_MESSAGES_FAILED.getMsg());
        }
        if(message.getIsDeleted() == 1){
            return ResponseDTO.error(MESSAGE_HAS_BEEN_DELETED,MESSAGE_HAS_BEEN_DELETED.getMsg());
        }
        int isDeleted = messageMapper.deleteMessageById(message.getMessageId());
        if(isDeleted == 0){
            return ResponseDTO.error(MESSAGE_DELETE_FAILED,MESSAGE_DELETE_FAILED.getMsg());
        }
      
        // 清理缓存
        try {
            UserVO userVo = UserHolder.getUser();
            if (userVo != null) {
                // 清理未读消息数量缓存
                stringRedisTemplate.delete(UNREAD_MESSAGE_COUNT_KEY + user.getId());
                // 清理消息列表缓存
                Set<String> keys = stringRedisTemplate.keys(MESSAGE_QUEUE_KEY + user.getId() + ":*");
                if (!keys.isEmpty()) {
                    stringRedisTemplate.delete(keys);
                }
            }
        } catch (Exception e) {
            log.error("清理缓存失败", e);
        }

        return ResponseDTO.ok("消息已删除");
    }


    /*
    *  用户批量删除消息
    * */
    @Override
    @Transactional
    public ResponseDTO<String> batchDeleteMessages(List<String> messageIds) {
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        //查询消息是否存在
        List<SseMessage> messages = messageMapper.selectBatchIds(messageIds);
        for(SseMessage message : messages) {
            if (message == null) {
                return ResponseDTO.error(MESSAGE_NOT_EXIST, MESSAGE_NOT_EXIST.getMsg());
            }
            if (!message.getReceiverId().equals(user.getId())) {
                return ResponseDTO.error(GET_USER_MESSAGES_FAILED, GET_USER_MESSAGES_FAILED.getMsg());
            }
            if (message.getIsDeleted() == 1) {
                return ResponseDTO.error(MESSAGE_HAS_BEEN_DELETED, MESSAGE_HAS_BEEN_DELETED.getMsg());
            }
        }
        int deletedCount = messageMapper.batchDeleteMessages(messageIds);
        if(deletedCount == 0){
            return ResponseDTO.error(MESSAGE_DELETE_FAILED,MESSAGE_DELETE_FAILED.getMsg());
        }

        //清理缓存
        try {
            //清理未读消息数量缓存
            stringRedisTemplate.delete(UNREAD_MESSAGE_COUNT_KEY + user.getId());
            //清理消息列表缓存
            Set<String> keys = stringRedisTemplate.keys(MESSAGE_QUEUE_KEY + user.getId() + ":*");
            if (!keys.isEmpty()) {
                stringRedisTemplate.delete(keys);
            }
        } catch (Exception e) {
            log.error("清理缓存失败", e);
        }


        return ResponseDTO.ok("批量删除消息成功，共删除" + deletedCount + "条消息");
    }

    /*
    * 获取消息详情
    * */
    @Override
    public ResponseDTO<MessageVO> getMessageDetail(String messageId) {
        //验证用户是否登录
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        Long userId = user.getId();
        //校验消息是否存在
        SseMessage message = messageMapper.selectById(messageId);
        if(message == null){
            return ResponseDTO.error(MESSAGE_NOT_EXIST,MESSAGE_NOT_EXIST.getMsg());
        }
        if(message.getIsDeleted() == 1){
            return ResponseDTO.error(MESSAGE_NOT_EXIST,MESSAGE_NOT_EXIST.getMsg());
        }
        //校验消息是否属于当前用户
        if(!message.getReceiverId().equals(userId)){
            return ResponseDTO.error(GET_USER_MESSAGES_FAILED,GET_USER_MESSAGES_FAILED.getMsg());
        }
        //获取消息详情
        MessageVO messageVO = new MessageVO();
        BeanUtils.copyProperties(message, messageVO);
        return ResponseDTO.ok(messageVO);
    }

    /*
     * 管理员紧急撤回消息
     * */
    @Override
    @Transactional
    public ResponseDTO<String> withdrawMessage(String messageId) {
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        try{
            // 检查消息是否在撤回时限内
            String recallKey = MESSAGE_RECALL_KEY + user.getId() + ":" + messageId;
            Boolean exists = stringRedisTemplate.hasKey(recallKey);

            if(!exists){
                //若Redis中不存在，检查数据库中的发送时间
                SseMessage message = messageMapper.selectById(messageId);
                if(message == null){
                    return ResponseDTO.error(MESSAGE_NOT_EXIST,MESSAGE_NOT_EXIST.getMsg());
                }
            //验证权限
                if(!message.getSenderId().equals(user.getId())){
                    return ResponseDTO.error(ADMIN_RECALL_FAILED,ADMIN_RECALL_FAILED.getMsg());
                }
            //检查是否超过10分钟撤回时限
                if(message.getSendTime().plusMinutes(10).isBefore(now())){
                    return ResponseDTO.error(MESSAGE_TIMEOUT_RECALL_FAILED,MESSAGE_TIMEOUT_RECALL_FAILED.getMsg());
                }
            }
            // 执行撤回操作
            SseMessage message = new SseMessage();
            message.setMessageId(Long.valueOf(messageId))
                   .setStatus(2)
                   .setRecallTime(now());
            int isRecall = messageMapper.updateById(message);
            if(isRecall == 0){
                return ResponseDTO.error(ADMIN_RECALL_FAILED,ADMIN_RECALL_FAILED.getMsg());
            }
        //从Redis中移除撤回标记
            stringRedisTemplate.delete(recallKey);

        //通知接收者消息已撤回
        SseMessage recalledMessage = messageMapper.selectById(messageId);
        if(recalledMessage != null && sseEmitterManager != null){
            MessageVO recallNotification = new MessageVO();
            recallNotification.setMessageType(recalledMessage.getMessageType())
                              .setMessageTitle("消息撤回通知")
                              .setMessageContent("对方已撤回一条消息");
            sseEmitterManager.sendMessageToUser(recalledMessage.getReceiverId(),recallNotification);
        }
        return ResponseDTO.ok("消息撤回成功");
        } catch (Exception e) {
            log.error("消息撤回失败", e);
            return ResponseDTO.error(ADMIN_RECALL_FAILED,ADMIN_RECALL_FAILED.getMsg());
        }
    }

}