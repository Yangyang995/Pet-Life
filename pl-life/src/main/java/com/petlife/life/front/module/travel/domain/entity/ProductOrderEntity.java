package com.petlife.life.front.module.travel.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 产品订单，与 t_product_order 一致（酒店/景区共用）
 */
@Data
@TableName("t_product_order")
@Schema(description = "产品订单实体")
public class ProductOrderEntity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("provider_id")
    @Schema(description = "供应商ID：酒店ID 景区ID")
    private Long providerId;

    @TableField("product_id")
    @Schema(description = "产品ID：酒店订单存房型ID；景区订单存 t_product.id 等")
    private Long productId;

    @TableField("type_id")
    @Schema(description = "订单类型：0酒店订单 1景区订单")
    private Integer typeId;

    @TableField("user_id")
    private Long userId;

    @TableField("order_no")
    private String orderNo;

    @TableField("product_count")
    private Integer productCount;

    @TableField("person_num")
    @Schema(description = "人数")
    private Integer personNum;

    @TableField("user_note")
    private String userNote;

    @TableField("check_in_time")
    @Schema(description = "入住/开始时间")
    private LocalDateTime checkInTime;

    @TableField("check_out_time")
    @Schema(description = "离店/结束时间")
    private LocalDateTime checkOutTime;

    @TableField("has_pet")
    private Boolean hasPet;

    @TableField("total_amount")
    private BigDecimal totalAmount;

    @TableField("discount_amount")
    private BigDecimal discountAmount;

    @TableField("actual_amount")
    private BigDecimal actualAmount;

    @TableField("status")
    @Schema(description = "0待支付 1已支付 2已取消 3已完成")
    private Integer status;

    @TableField("expire_time")
    private LocalDateTime expireTime;

    @TableField(value = "created_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField("pay_time")
    private LocalDateTime payTime;
}
