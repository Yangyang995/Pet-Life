package com.petlife.life.front.module.chat.doamin.entity;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class WebSocketFosterMessage {
    private Long senderId;
    private String senderUsername;
    private String senderAvatar;
    private Long receiverId;
    private String serviceTitle;

    private String serviceDescription;

    private Integer serviceType;

    private BigDecimal servicePrice;

    private String servicePetType;

    public WebSocketFosterMessage(Long senderId, String senderUsername, String senderAvatar,
                                  Long receiverId, String serviceTitle, String serviceDescription,
                                  Integer serviceType, BigDecimal servicePrice, String servicePetType) {
        this.senderId = senderId;
        this.senderUsername = senderUsername;
        this.senderAvatar = senderAvatar;
        this.receiverId = receiverId;
        this.serviceTitle = serviceTitle;
        this.serviceDescription = serviceDescription;
        this.serviceType = serviceType;
        this.servicePrice = servicePrice;
        this.servicePetType = servicePetType;
    }
}
