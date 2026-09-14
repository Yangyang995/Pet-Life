package com.petlife.life.front.module.chat.doamin.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.poi.hpsf.Decimal;

@Data
@NoArgsConstructor
public class WebSocketShopMessage {
    private Long senderId;
    private String senderUsername;
    private String senderAvatar;
    private Long receiverId;

    private String shopTitle;

    private Double shopPrice;

    private Long shopSales;

    private String shopMainImage;

    public WebSocketShopMessage(Long senderId, String senderUsername, String senderAvatar,
                                Long receiverId, String shopTitle, Double shopPrice, Long shopSales,
                                String shopMainImage) {
        this.senderId = senderId;
        this.senderUsername = senderUsername;
        this.senderAvatar = senderAvatar;
        this.receiverId = receiverId;
        this.shopTitle = shopTitle;
        this.shopPrice = shopPrice;
        this.shopSales = shopSales;
        this.shopMainImage = shopMainImage;
    }
}
