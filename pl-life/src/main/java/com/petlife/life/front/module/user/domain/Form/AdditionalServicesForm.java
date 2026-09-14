package com.petlife.life.front.module.user.domain.Form;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AdditionalServicesForm {
    /**
     * 服务id
     */
    private Long serviceId;
    /**
     * 附加服务名称
     */
    private String title;

    /**
     * 统一价格（元）
     */
    private BigDecimal price;
}
