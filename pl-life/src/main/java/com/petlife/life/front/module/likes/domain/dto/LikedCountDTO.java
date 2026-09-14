package com.petlife.life.front.module.likes.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LikedCountDTO {
    private Long bizId;
    private Integer count;
}
