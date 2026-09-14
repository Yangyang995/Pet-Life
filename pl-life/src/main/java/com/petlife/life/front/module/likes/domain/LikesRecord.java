package com.petlife.life.front.module.likes.domain;


import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 
 * @TableName t_likes_record
 */
@TableName(value ="t_likes_record")
@Data
public class LikesRecord {
    /**
     * 主键
     */
    private Long id;

    /**
     * 
     */
    private Long userId;

    /**
     * 
     */
    private Long bizId;

    /**
     * 业务类型 1:order.review
     */
    private Integer bizType;

    /**
     * 
     */
    private LocalDateTime createTime;

    /**
     * 
     */
    private LocalDateTime updateTime;

}