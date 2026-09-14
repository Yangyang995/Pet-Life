package com.petlife.life.front.module.user.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 附加服务实体类
 * 对应表：foster_additional_services
 */
@Data
@TableName("foster_additional_services") // 与数据库表名严格对应
public class FosterAdditionalServices {

    /**
     * 附加服务ID（主键，自增）
     */
    private Long id;

    /**
     * 附加服务名称
     */
    private String title;

    /**
     * 服务id
     */
    private Long serviceId;

    /**
     * 统一价格（元）
     */
    private BigDecimal price;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}