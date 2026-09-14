package com.petlife.life.front.module.user.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * <p>
 * UserShopInfo
 * </p>
 *
 * @author han
 * @Date 2025/12/19 20:10
 */
@Data
@Accessors(chain = true)
public class UserShopInfo {

    @Schema(description = "商铺id")
    private String shopId;

    @Schema(description = "商铺id")
    private String shopName;

    @Schema(description = "商铺id")
    private String shopStatus;

}
