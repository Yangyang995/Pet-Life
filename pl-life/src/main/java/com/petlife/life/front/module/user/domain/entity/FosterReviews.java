package com.petlife.life.front.module.user.domain.entity;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 评价表实体类
 */
@Data
@TableName("foster_reviews") // 对应数据库表名
public class FosterReviews {
    /**
     * 评价ID（主键）
     */
    @TableId(type = IdType.AUTO) // 自增主键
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
     * 服务ID
     */
    private Long serviceId;

    /**
     * 服务评分（1-5）
     */
    private Integer serviceScore;

    /**
     * 环境评分（1-5）
     */
    private Integer environmentScore;

    /**
     * 沟通评分（1-5）
     */
    private Integer communicationScore;

    /**
     * 综合评分
     */
    private BigDecimal overallScore;

    /**
     * 评价内容
     */
    private String comment;

    /**
     * 评价图片（JSON格式，可存储多个图片URL）
     */
    private String reviewPhotos;

    @JsonIgnore
    public List<String> getReviewPhotosList() {
        if (this.reviewPhotos == null) {
            return new ArrayList<>();
        }
        return JSONUtil.toList(this.reviewPhotos, String.class);
    }

    public void setReviewPhotosList(List<String> reviewPhotos) {
        this.reviewPhotos = JSONUtil.toJsonStr(reviewPhotos);
    }

    /**
     * 状态：0-隐藏 1-显示
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}