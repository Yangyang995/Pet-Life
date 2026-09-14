package com.petlife.life.front.module.user.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.poi.hpsf.Decimal;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 寄养服务表实体类
 * 对应数据库表：foster_services
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("foster_services") // 绑定数据库表名
public class FosterServices {

    /**
     * 服务ID
     */
    private Long id;

    /**
     * 寄养方ID
     */
    private Long providerId;

    /**
     * 服务标题
     */
    private String title;

    /**
     * 服务描述
     */
    private String description;

    /**
     * 服务类型：1-家庭寄养 2-专业寄养
     */
    private Integer serviceType;

    /**
     * 基础价格/天（decimal(10,2)对应Java的BigDecimal）
     */
    private BigDecimal basePrice;

    /**
     * 可接受宠物类型（json类型，存储List<String>）
     * 需配合MyBatis-Plus的TypeHandler或手动JSON转换
     */
    @TableField(value = "pet_types")
    private String petTypes;

    /**
     * 每天最多接待宠物数
     */
    private Integer maxPets;

    /**
     * 最大体重限制
     */
    private Integer maxWeight;

    /**
     * 状态：0-下架 1-上架
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}