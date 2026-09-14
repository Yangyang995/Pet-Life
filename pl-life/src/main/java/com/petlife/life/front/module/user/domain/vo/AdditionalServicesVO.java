package com.petlife.life.front.module.user.domain.vo;

import com.petlife.life.front.module.user.domain.entity.FosterAdditionalServices;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.math.BigDecimal;

@Data
public class AdditionalServicesVO {

    private Long id;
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

    public static AdditionalServicesVO from(FosterAdditionalServices fosterAdditionalServices) {
        AdditionalServicesVO additionalServicesVO = new AdditionalServicesVO();
        BeanUtils.copyProperties(fosterAdditionalServices, additionalServicesVO);
        return additionalServicesVO;
    }
}
