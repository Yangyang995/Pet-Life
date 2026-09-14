package com.petlife.life.front.module.shop.module_market.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * ProductBrowseHistoryEntity
 * </p>
 * 商品浏览历史记录实体类
 * @author han
 * @Date 2026/3/17 10:52
 */
@Data
@TableName("t_shop_product_browse_history")
public class ProductBrowseHistoryEntity {

    @Schema(description = "浏览历史记录id")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "用户id")
    private Long userId;

    @Schema(description = "商品id")
    private Long productId;

    @Schema(description = "浏览时间(开始时间)")
    private LocalDateTime browseTime;

    @Schema(description = "浏览时长(秒)")
    private Integer durationSeconds;

    public ProductBrowseHistoryEntity() {
        this.browseTime = LocalDateTime.now();
    }

    public ProductBrowseHistoryEntity(Long userId, Long productId) {
        this.userId = userId;
        this.productId = productId;
        this.browseTime = LocalDateTime.now();
        this.durationSeconds = 0;
    }

}
