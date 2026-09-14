package com.petlife.base.config;

import com.alibaba.fastjson.JSON;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.net.URI;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class MyWebSocketHandler extends TextWebSocketHandler {

    private static final Logger logger = LoggerFactory.getLogger(MyWebSocketHandler.class);
    // 存储在线用户：key=userId，value=WebSocketSession
    private static final ConcurrentHashMap<Long, WebSocketSession> ONLINE_SESSIONS = new ConcurrentHashMap<>();

    // ------------------------------ 连接建立 ------------------------------
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Long userId = parseUserIdFromUrl(session);
        if (userId == null) {
            logger.warn("WebSocket连接失败：未解析到有效userId，关闭连接");
            session.close(new CloseStatus(HttpStatus.BAD_REQUEST.value(), "无效的用户ID"));
            return;
        }

        // 存储会话（如果已存在相同userId的连接，先关闭旧连接）
        if (ONLINE_SESSIONS.containsKey(userId)) {
            WebSocketSession oldSession = ONLINE_SESSIONS.get(userId);
            if (oldSession.isOpen()) {
                oldSession.close(new CloseStatus(CloseStatus.POLICY_VIOLATION.getCode(), "同一用户已建立连接"));
            }
            ONLINE_SESSIONS.remove(userId);
        }

        session.getAttributes().put("userId", userId);
        ONLINE_SESSIONS.put(userId, session);
        logger.info("用户 {} 建立WebSocket连接，当前在线人数: {}", userId, ONLINE_SESSIONS.size());

        // 可选：向用户发送连接成功通知
        sendMessageToUser(userId, buildResponse("success", "连接成功", null));
    }

    // ------------------------------ 消息处理（核心） ------------------------------
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        Long senderId = (Long) session.getAttributes().get("userId");
        String payload = message.getPayload();

        // 1. 校验消息合法性
        if (senderId == null || payload == null || payload.isEmpty()) {
            logger.warn("无效消息：发送者未认证或消息为空");
            sendMessageToUser(senderId, buildResponse("fail", "无效消息", null));
            return;
        }

        // 2. 解析消息（按约定的JSON格式解析，示例：ChatMessageDTO）
        ChatMessageDTO chatMsg;
        try {
            chatMsg = JSON.parseObject(payload, ChatMessageDTO.class);
        } catch (Exception e) {
            logger.error("消息格式错误：{}", payload, e);
            sendMessageToUser(senderId, buildResponse("fail", "消息格式错误", null));
            return;
        }

        // 3. 校验消息必填字段
        Long receiverId = chatMsg.getReceiverId();
        if (receiverId == null) {
            sendMessageToUser(senderId, buildResponse("fail", "接收者ID不能为空", null));
            return;
        }

        // 4. 转发消息给接收者（核心逻辑）
        logger.info("用户 {} 发送消息给 {}: {}", senderId, receiverId, payload);
        sendMessageToUser(receiverId, buildResponse("message", "收到消息", chatMsg));

        // 5. 可选：消息持久化（存入数据库，参考你之前的foster_chat_msg表）
        // saveMessageToDB(chatMsg, senderId);
    }

    // ------------------------------ 异常处理 ------------------------------
    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        Long userId = (Long) session.getAttributes().get("userId");
        logger.error("用户 {} 的WebSocket连接发生异常", userId, exception);
        // 异常时清理会话
        if (userId != null) {
            ONLINE_SESSIONS.remove(userId);
        }
        if (session.isOpen()) {
            session.close(CloseStatus.SERVER_ERROR);
        }
    }

    // ------------------------------ 连接关闭 ------------------------------
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        Long userId = (Long) session.getAttributes().get("userId");
        if (userId != null) {
            ONLINE_SESSIONS.remove(userId);
            logger.info("用户 {} 断开WebSocket连接，原因：{}，当前在线人数: {}",
                    userId, status.getReason(), ONLINE_SESSIONS.size());
        } else {
            logger.warn("未知用户断开WebSocket连接，原因：{}", status.getReason());
        }
    }

    // ------------------------------ 工具方法 ------------------------------

    /**
     * 解析URL中的userId参数
     */
    private Long parseUserIdFromUrl(WebSocketSession session) {
        try {
            URI uri = session.getUri();
            if (uri == null) {
                logger.error("WebSocket连接URI为空");
                return null;
            }

            String query = uri.getQuery();
            if (query == null || query.isEmpty()) {
                logger.warn("URL无查询参数");
                return null;
            }

            for (String param : query.split("&")) {
                String[] keyValue = param.split("=");
                if (keyValue.length == 2 && "userId".equals(keyValue[0])) {
                    return Long.parseLong(keyValue[1]);
                }
            }
            logger.warn("URL中未找到userId参数");
            return null;
        } catch (NumberFormatException e) {
            logger.error("userId不是有效数字", e);
            return null;
        } catch (Exception e) {
            logger.error("解析userId异常", e);
            return null;
        }
    }

    /**
     * 向指定用户发送消息（重载，支持对象序列化）
     */
    public static void sendMessageToUser(Long userId, Object data) {
        if (data == null) {
            logger.warn("发送消息为空，用户：{}", userId);
            return;
        }
        String jsonMsg = JSON.toJSONString(data);
        sendMessageToUser(userId, jsonMsg);
    }

    /**
     * 向指定用户发送消息（基础方法）
     */
    public static void sendMessageToUser(Long userId, String message) {
        if (userId == null || message == null) {
            logger.warn("用户ID或消息为空");
            return;
        }

        WebSocketSession session = ONLINE_SESSIONS.get(userId);
        if (session != null && session.isOpen()) {
            try {
                session.sendMessage(new TextMessage(message));
                logger.debug("向用户 {} 发送消息：{}", userId, message);
            } catch (IOException e) {
                logger.error("向用户 {} 发送消息失败", userId, e);
            }
        } else {
            logger.warn("用户 {} 不在线或连接已关闭", userId);
            // 可选：离线消息处理（存入数据库，用户上线后推送）
            // saveOfflineMessage(userId, message);
        }
    }

    /**
     * 构建统一的响应格式（前后端约定）
     */
    private <T> Map<String, Object> buildResponse(String code, String msg, T data) {
        Map<String, Object> response = new ConcurrentHashMap<>();
        response.put("code", code); // success/fail/message
        response.put("msg", msg);
        response.put("data", data);
        return response;
    }

    // ------------------------------ 内部DTO类（消息传输格式） ------------------------------
    @Data
    public static class ChatMessageDTO {
        private Long receiverId; // 接收者ID（必填）
        private String content;  // 文本内容（可选）
        private String image;    // 图片链接（可选）
        private String video;    // 视频链接（可选）
    }
}