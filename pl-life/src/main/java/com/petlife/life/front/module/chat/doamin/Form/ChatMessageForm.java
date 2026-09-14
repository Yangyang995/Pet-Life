package com.petlife.life.front.module.chat.doamin.Form;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class ChatMessageForm {
    private Long receiverId; // 接收者ID（必填）
    private String content;  // 文本内容（可选）
    private MultipartFile image;    // 图片链接（可选）
    private MultipartFile video;    // 视频链接（可选）
}
