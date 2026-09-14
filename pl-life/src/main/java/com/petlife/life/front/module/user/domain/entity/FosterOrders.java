package com.petlife.life.front.module.user.domain.entity;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 寄养订单实体类
 * 对应表：foster_orders
 */
@Data
@TableName("foster_orders")
public class FosterOrders {

    /**
     * 订单ID（主键）
     */
    private Long id;

    /**
     * 订单编号
     */
    private Long orderNo;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 寄养方ID
     */
    private Long providerId;

    /**
     * 服务ID（关联foster_services表）
     */
    private Long serviceId;

    /**
     * 宠物类型
     */
    private String petType;

    /**
     * 宠物姓名
     */
    private String petName;

    /**
     * 开始日期
     */
    private Date startDate;

    /**
     * 结束日期
     */
    private Date endDate;

    /**
     * 总天数
     */
    private Integer totalDays;

    /**
     * 每日价格
     */
    private BigDecimal dailyPrice;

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
     * 图片资料
     */
    private String pictureUrl;
    @JsonIgnore
    public List<String> getPictureUrlList() {
        if (this.pictureUrl == null) {
            return new ArrayList<>();
        }
        return JSONUtil.toList(this.pictureUrl, String.class);
    }

    public void setPictureUrlList(List<String> pictureUrlList) {
        this.pictureUrl = JSONUtil.toJsonStr(pictureUrlList);
    }



    /**
     * 订单状态：0.待确认 1.待支付 2.进行中 3.已完成...
     */
    private Integer orderStatus;

    /**
     * 用户备注
     */
    private String userNotes;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}