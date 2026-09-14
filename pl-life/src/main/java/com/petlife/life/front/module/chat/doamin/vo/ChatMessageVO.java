package com.petlife.life.front.module.chat.doamin.vo;

import lombok.Data;
import org.apache.poi.hpsf.Decimal;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ChatMessageVO {
    private Long msgId; // 消息ID
    private Long senderId; // 发送者ID
    private String senderUsername; // 发送者用户名
    private String senderAvatar; // 发送者头像
    private Long receiverId; // 接收者ID
    private String content; // 文本内容（null则为媒体消息）
    private String image; // 图片链接（null则非图片消息）
    private String video; // 视频链接（null则非视频消息）
    private String msgType; // 消息类型（text/image/video，方便前端渲染）
    private Integer isRead; // 是否已读（0未读/1已读）
    private LocalDateTime sendTime; // 发送时间
    private String shopTitle;
    private Double shopPrice;
    private Long shopSales;
    private String shopMainImage;
    private String serviceTitle;

    private String serviceDescription;

    private Integer serviceType;

    private BigDecimal servicePrice;

    private String servicePetType;
}