package com.petlife.life.front.module.user.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 订单-附加服务关联表实体类
 * 对应表：foster_order_additional_services
 */
@Data
@TableName("foster_order_additional_services") // 与数据库表名严格对应
public class FosterOrderAdditionalServices {

    /**
     * 关联记录ID（主键，自增）
     */
    private Long id;

    /**
     * 订单编号
     */
    private Long orderNo;

    /**
     * 附加服务ID
     */
    private Long additionalServiceId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}