package com.petlife.life.front.module.board.controller;

import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.time.LocalTime;

@RestController
public class ReactiveSseController {

    @GetMapping(path = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> streamEvents() {
        return Flux.interval(Duration.ofSeconds(1)) // 每秒产生一个数字
                .map(sequence -> ServerSentEvent.<String>builder()
                        .id(String.valueOf(sequence)) // 事件ID
                        .event("periodic-event") // 事件类型
                        .data("SSE - " + LocalTime.now().toString()) // 数据
                        .build()
                );
    }
}