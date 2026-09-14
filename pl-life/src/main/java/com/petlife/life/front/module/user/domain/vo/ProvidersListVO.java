package com.petlife.life.front.module.user.domain.vo;

import com.petlife.life.front.module.foster.domain.entity.FosterProviderEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProvidersListVO {

    /**
     * 名称
     */
    private String name;

    /**
     * 描述
     */
    private String description;

    /**
     * 综合评分
     */
    private BigDecimal totalScore;

    public static ProvidersListVO fromEntity(FosterProviderEntity fosterProviders) {
        return new ProvidersListVO(
                fosterProviders.getName(),
                fosterProviders.getDescription(),
                fosterProviders.getTotalScore()
        );
    }
}
