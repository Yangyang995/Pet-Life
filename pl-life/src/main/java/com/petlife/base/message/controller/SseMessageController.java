package com.petlife.base.message.controller;

import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.message.domain.form.MessageQueryForm;
import com.petlife.base.message.domain.form.MessageSendForm;
import com.petlife.base.message.domain.form.MessageSendFormTwo;
import com.petlife.base.message.domain.vo.MessageVO;
import com.petlife.base.message.manager.SseEmitterManager;
import com.petlife.base.message.service.ISseMessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

/**
 * <p>
 * SseMessageController
 * </p>
 * 站内信息服务控制器
 * @author han
 * @Date 2026/3/19 17:32
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/In-site/message")
@Tag(name = "站内信息服务",description = "提供站内信息服务")
public class SseMessageController {

    private final ISseMessageService sseMessageService;
    private final SseEmitterManager sseEmitterManager;

    @Operation(summary = "建立SSE连接，接收实时消息")
    @GetMapping("/sse/connect")
    public SseEmitter connectSse(@RequestParam Long userId) {
        return sseEmitterManager.createSseEmitter(userId);
    }

    @Operation(summary = "发送站内消息(单播)")
    @PostMapping("/single-send")
    @PreAuthorize("hasRole('admin')")
    public ResponseDTO<String> sendMessage(@RequestBody MessageSendForm messageSendForm) {
        return sseMessageService.sendMessage(messageSendForm);
    }

    @PreAuthorize("hasRole('admin')")
    @Operation(summary = "发送广播消息(组播)")
    @PostMapping("/broadcast-send")
    public ResponseDTO<String> sendBroadcastMessage(@RequestBody MessageSendForm messageSendForm) {
        return sseMessageService.sendBroadcastMessage(messageSendForm);
    }

    @Operation(summary = "分页查询我的消息")
    @PostMapping("/queryMyMessage")
    public ResponseDTO<PageResult<MessageVO>> getMyMessage(@RequestBody MessageQueryForm queryForm) {
        return sseMessageService.getMyMessage(queryForm);
    }

    @Operation(summary = "获取消息详情")
    @GetMapping("/detail/{messageId}")
    public ResponseDTO<MessageVO> getMessageDetail(@PathVariable String messageId) {
        return sseMessageService.getMessageDetail(messageId);
    }

    @Operation(summary = "标记消息为已读")
    @PostMapping("/mark/read/{messageId}")
    public ResponseDTO<String> markAsRead(@PathVariable String messageId) {
        return sseMessageService.markAsRead(messageId);
    }

    @Operation(summary = "用户将所有消息标记为已读")
    @PostMapping("/mark/read-all")
    public ResponseDTO<String> markAllAsRead() {
        return sseMessageService.markAllAsRead();
    }

    @Operation(summary = "获取用户未读消息数量")
    @GetMapping("/unread/count")
    public ResponseDTO<Integer> getUnreadCount() {
        return sseMessageService.getUnreadCount();
    }

    @Operation(summary = "用户删除消息")
    @PostMapping("/delete/{messageId}")
    public ResponseDTO<String> deleteMessage(@PathVariable String messageId) {
        return sseMessageService.deleteMessage(messageId);
    }

    @Operation(summary = "批量删除消息")
    @PostMapping("/batch/delete")
    public ResponseDTO<String> batchDeleteMessages(@RequestBody List<String> messageIds) {
        return sseMessageService.batchDeleteMessages(messageIds);
    }

    @PreAuthorize("hasRole('admin')")
    @Operation(summary = "管理员撤回消息",description = "后台管理员紧急撤回消息")
    @PostMapping("/withdraw/{messageId}")
    public ResponseDTO<String> withdrawMessage(@PathVariable String messageId) {
        return sseMessageService.withdrawMessage(messageId);
    }
}