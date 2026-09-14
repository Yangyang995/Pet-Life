package com.petlife.life.front.module.shop.module_product.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * AddressVO
 * </p>
 *
 * @author han
 * @since 2025/11/20
 */
@Data
public class AddressVO {
    @Schema(description = "省份")
    private String province;

    @Schema(description = "城市")
    private String city;

}
