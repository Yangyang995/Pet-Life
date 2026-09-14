package com.petlife.life.front.module.chat.doamin.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ShopListV0 {
    private Long shopId;
    private String shopName;
    private String shopAvatar;
    private Integer unreadCount;
    private String lastMsgContent;
    private LocalDateTime lastMsgTime;


}
