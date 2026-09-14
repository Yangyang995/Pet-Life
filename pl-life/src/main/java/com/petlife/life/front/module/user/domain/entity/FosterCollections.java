package com.petlife.life.front.module.user.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 宠物寄养购物车实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("foster_collections") // 对应数据库表名
public class FosterCollections {

    /**
     * 收藏表ID（主键）
     */
    @TableId(type = IdType.AUTO) // 自增主键
    private Long id;

    /**
     * 用户ID（关联user表）
     */
    private Long userId;

    /**
     * 寄养服务提供方ID（关联foster_providers表）
     */
    private Long providerId;

    /**
     * 寄养服务ID（关联foster_services表）
     */
    private Long serviceId;

    /**
     * 逻辑删除标记（0-未删除，1-已删除）
     * MyBatis-Plus 逻辑删除注解（若使用JPA可省略）
     */
    private Integer isDeleted;

    /**
     * 收藏时间
     */
    private LocalDateTime createTime;

    /**
     * 最后修改时间
     */
    private LocalDateTime updateTime;
}