package com.petlife.life.front.module.shop.module_product.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.shop.module_product.enums.ShopStatusEnum;
import com.petlife.life.front.module.shop.module_product.enums.ShopTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * <p>
 * ShopVO
 * </p>
 *
 * @author han
 * @since 2025/11/25
 */
@Data
public class ShopVO {

    @Schema(description = "商铺名称")
    private String shopName;

    @Schema(description = "商铺头像")
    private String shopAvatar;

    @Schema(description = "店铺类型（1-个人店，2-企业店，3-旗舰店，4-专卖店）")
    private ShopTypeEnum shopType;

    @Schema(description = "商铺简介")
    private String description;

    @Schema(description = "店铺状态（0-未开业，1-正常营业，2-暂停营业，3-违规冻结，4-已注销）")
    private ShopStatusEnum status;

    @Schema(description = "开业时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime openTime;

    @Schema(description = "商铺信誉分(1-5分)")
    private Integer creditScore;


}
