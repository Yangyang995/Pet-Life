package com.petlife.life.front.module.ai.controller;

import com.petlife.life.front.module.ai.service.AiChatService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

import java.io.IOException;

@Slf4j
@RestController
@RequestMapping("/api/ai/chat")
public class AiChatController {

    private final AiChatService aiChatService;

    public AiChatController(AiChatService aiChatService) {
        this.aiChatService = aiChatService;
    }

//    @PostMapping("/AiChatFlux")
//    @Operation(summary = "AI聊天 - 流式返回")
//    public SseEmitter chatFlux(
//            @RequestParam String memoryId,
//            @RequestParam String message
//    ) {
//        SseEmitter emitter = new SseEmitter(60000L);
//
//        if (message == null || message.trim().isEmpty()) {
//            send(emitter, "消息内容不能为空");
//            return emitter;
//        }
//
//        try {
//            Flux<String> aiFlux = aiChatService.chat(memoryId, message);
//
//            aiFlux.subscribe(
//                    chunk -> send(emitter, chunk),
//                    err -> {
//                        log.error("AI异常", err);
//                        send(emitter, "AI服务暂时不可用");
//                    },
//                    () -> {
//                        send(emitter, "[DONE]");
//                        emitter.complete();
//                    }
//            );
//
//        } catch (Exception e) {
//            log.error("聊天失败", e);
//            send(emitter, "AI服务初始化失败");
//        }
//
//        return emitter;
//    }
//
//    // 统一发送工具
//    private void send(SseEmitter emitter, String content) {
//        try {
//            emitter.send(content);
//        } catch (IOException e) {
//            emitter.completeWithError(e);
//        }
//    }
@GetMapping(value = "/AiChatFlux", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
@Operation(summary = "AI聊天 - 流式返回")
public Flux<String> chatFlux(
        @RequestParam String memoryId,
        @RequestParam String message
) {
    // 1. 参数校验：空消息直接返回错误提示流
    if (message == null || message.trim().isEmpty()) {
        return Flux.just("消息内容不能为空", "[DONE]");
    }

    try {
        // 2. 直接返回AI服务的Flux流，末尾追加[DONE]标记
        return aiChatService.chat(memoryId, message)
                // 捕获AI服务异常，返回友好提示
                .onErrorResume(err -> {
                    log.error("AI异常", err);
                    return Flux.just("AI服务暂时不可用", "[DONE]");
                })
                // 流结束时自动追加[DONE]
                .concatWith(Flux.just("[DONE]"));

    } catch (Exception e) {
        log.error("聊天失败", e);
        return Flux.just("AI服务初始化失败", "[DONE]");
    }
}
}