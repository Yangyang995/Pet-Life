package com.petlife.life.front.module.travel.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.petlife.base.common.handler.StringListTypeHandler;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 酒店实体类
 * 
 * @author PetLife
 * @TableName t_hotel
 */
@Data
@TableName("t_hotel")
@Schema(description = "酒店实体类")
public class HotelEntity {
    
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;
    
    /**
     * 注册者ID
     */
    @TableField("user_id")
    @Schema(description = "注册者ID")
    private Long userId;
    
    /**
     * 宠物政策ID
     */
    @TableField("pet_policy_id")
    @Schema(description = "宠物政策ID")
    private Long petPolicyId;
    
    /**
     * 酒店名称
     */
    @Schema(description = "酒店名称")
    private String name;
    
    /**
     * 图片URL
     */
    @TableField(value = "picture", typeHandler = StringListTypeHandler.class)
    @Schema(description = "图片URL")
    private List<String> picture;
    
    /**
     * 是否允许带宠物
     */
    @TableField("is_pet_friendly")
    @Schema(description = "是否允许带宠物")
    private Integer isPetFriendly;
    
    /**
     * 省份
     */
    @Schema(description = "省份")
    private String province;
    
    /**
     * 城市
     */
    @Schema(description = "城市")
    private String city;
    
    /**
     * 区县
     */
    @Schema(description = "区县")
    private String district;
    
    /**
     * 详细地址
     */
    @Schema(description = "详细地址")
    private String address;
    
    /**
     * 纬度
     */
    @Schema(description = "纬度")
    private BigDecimal latitude;
    
    /**
     * 经度
     */
    @Schema(description = "经度")
    private BigDecimal longitude;
    
    /**
     * 酒店星级
     */
    @TableField("star_level")
    @Schema(description = "酒店星级")
    private Integer starLevel;
    
    /**
     * 联系电话
     */
    @Schema(description = "联系电话")
    private String phone;
    
    /**
     * 评分
     */
    @Schema(description = "评分")
    private BigDecimal rating;
    
    /**
     * 状态：1正常 0下架
     */
    @Schema(description = "状态：1正常 0下架")
    private Integer status;
    
    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}