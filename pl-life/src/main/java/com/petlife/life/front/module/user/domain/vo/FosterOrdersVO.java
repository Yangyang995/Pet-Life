package com.petlife.life.front.module.user.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class FosterOrdersVO {
    /**
     * 订单编号
     */
    private Long orderNo;
    private Date startDate;//寄养开始时间
    private Date endDate;//寄养结束时间
    private String petType;//宠物类型
    /**
     * 订单总金额
     */
    private BigDecimal totalAmount;
    /**
     * 特殊要求
     */
    private String specialRequirements;

    /**
     * 紧急联系电话
     */
    private String emergencyPhone;
    /**
     * 订单状态：0.待确认 1.待支付 2.进行中 3.已完成...
     */
    private Integer orderStatus;
    /**
     * 用户备注
     */
    private String userNotes;

}
