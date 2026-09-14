package com.petlife.base.message.manager;

import com.petlife.base.message.domain.vo.MessageVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * <p>
 * SseEmitterManager
 * </p>
 * SSE连接管理器，管理所有活跃的SSE连接
 *
 * @author han
 * @since 2025/11/28
 */
@Slf4j
@Component
public class SseEmitterManager {

    //存储用户ID到SSE连接的映射
    private final Map<Long,SseEmitter> sseEmitterMap  = new ConcurrentHashMap<>();

    //存储用户ID到最后活动时间的映射
    private final Map<Long, LocalDateTime> lastActivityMap = new ConcurrentHashMap<>();

    //心跳间隔(ms)
    private static final long HEARTBEAT_INTERVAL = 1000 * 60 * 5;  //5分钟

    //超时时间(ms)
    private static final long TIMEOUT = 1000 * 60 * 30;  //30分钟

    //连接清理间隔(ms)
    private static final long CLEANUP_INTERVAL = 1000 * 60 * 10;  //10分钟

    //定时任务线程池，用于发送心跳
    private static final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);

    public SseEmitterManager(){
        //启动心跳任务
       scheduler.scheduleAtFixedRate(this::sendHeartbeat, HEARTBEAT_INTERVAL, HEARTBEAT_INTERVAL, TimeUnit.MILLISECONDS);
        // 启动连接清理任务
        scheduler.scheduleAtFixedRate(this::cleanupInactiveConnections, CLEANUP_INTERVAL, CLEANUP_INTERVAL, TimeUnit.MILLISECONDS);
    }

    /*
    * 创建SSE连接
    * */
    public SseEmitter createSseEmitter(Long userId){
        //关闭已有连接
        closeConnection(userId);
        // 创建SSE连接，设置超时时间
        SseEmitter sseEmitter = new SseEmitter(TIMEOUT);
        // 设置连接关闭回调
        sseEmitter.onCompletion(() -> {
            sseEmitterMap.remove(userId);
            lastActivityMap.remove(userId);});

        sseEmitter.onError(throwable -> {
            sseEmitterMap.remove(userId);
            lastActivityMap.remove(userId);});

        sseEmitter.onTimeout(() -> {
            sseEmitterMap.remove(userId);
            lastActivityMap.remove(userId);
        });

        // 存储连接
        sseEmitterMap.put(userId,sseEmitter);
        lastActivityMap.put(userId,LocalDateTime.now());
        log.info("创建SSE连接: userId={}, 当前连接数={}", userId, sseEmitterMap.size());

        return sseEmitter;
    }


    /*
    * 发送消息给指定用户
    * */
    public void sendMessageToUser(Long userId, MessageVO message){
        SseEmitter sseEmitter = sseEmitterMap.get(userId);
        if (sseEmitter != null) {
            try {
                sseEmitter.send(message);
                lastActivityMap.put(userId, LocalDateTime.now());
                log.debug("发送消息给用户: userId={}, message={}", userId, message);
                return;
            } catch (Exception e) {
                log.error("发送消息失败: userId={}", userId, e);
                sseEmitterMap.remove(userId);
                lastActivityMap.remove(userId);
                return;
            }
        }
        log.debug("用户不在线: userId={}", userId);
    }

    /*
    * 发送心跳消息
    * */
    private void sendHeartbeat(){
        for(Map.Entry<Long,SseEmitter> entry : sseEmitterMap.entrySet()) {
            try {
                SseEmitter.SseEventBuilder event = SseEmitter.event()
                          .data("ping")
                          .id("heartbeat")
                          .name("heartbeat");
                entry.getValue().send(event);
                lastActivityMap.put(entry.getKey(), LocalDateTime.now());
            } catch (Exception e) {
                log.error("发送心跳失败: userId={}", entry.getKey(), e);
                sseEmitterMap.remove(entry.getKey());
                lastActivityMap.remove(entry.getKey());
            }
        }
    }

    /*
     * 清理不活跃的连接
     * */
    private void cleanupInactiveConnections() {
        LocalDateTime now = LocalDateTime.now();
        List<Long> inactiveUsers = new ArrayList<>();

        for(Map.Entry<Long, LocalDateTime> entry : lastActivityMap.entrySet()) {
            if (entry.getValue().plusMinutes(15).isBefore(now)) {
                inactiveUsers.add(entry.getKey());
            }
        }

        for (Long userId : inactiveUsers) {
            closeConnection(userId);
            log.info("清理不活跃的SSE连接: userId={}", userId);
        }
    }

    /*
    * 获取在线用户数量
    * */
    public long getOnlineCount(){
        return sseEmitterMap.size();
    }


    /*
    * 判断用户是否在线
    * */
    public boolean isUserOnline(Long userId){
        return sseEmitterMap.containsKey(userId);
    }


    /*
    * 主动关闭用户的sse连接
    * */
    public void closeConnection(Long userId){
        SseEmitter sseEmitter = sseEmitterMap.remove(userId);
        if (sseEmitter != null) {
            sseEmitter.complete();
            lastActivityMap.remove(userId);
            log.info("关闭SSE连接: userId={}", userId);
        }
    }

    //获取在线用户的id集合
    public Set<Long> getOnlineUserIds() {
        if (sseEmitterMap.isEmpty()) {
            return new HashSet<>();
        }
        return new HashSet<>(sseEmitterMap.keySet());
    }

    //广播消息给所有在线用户
    public void broadcastMessage(MessageVO messageVO) {
        for (Long userId : getOnlineUserIds()) {
            sendMessageToUser(userId, messageVO);
        }
    }
}




