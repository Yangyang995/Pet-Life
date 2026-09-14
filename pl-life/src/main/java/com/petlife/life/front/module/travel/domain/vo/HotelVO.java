package com.petlife.life.front.module.travel.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 酒店视图对象
 */
@Data
@Schema(description = "酒店视图对象")
public class HotelVO {
    
    @Schema(description = "主键ID")
    private Long id;
    
    @Schema(description = "注册者ID")
    private Long userId;
    
    @Schema(description = "宠物政策ID")
    private Long petPolicyId;
    
    @Schema(description = "酒店名称")
    private String name;
    
    @Schema(description = "图片URL")
    private List<String> picture;
    
    @Schema(description = "是否允许带宠物 1允许 0不允许")
    private Integer isPetFriendly;
    
    @Schema(description = "省份")
    private String province;
    
    @Schema(description = "城市")
    private String city;
    
    @Schema(description = "区县")
    private String district;
    
    @Schema(description = "详细地址")
    private String address;
    
    @Schema(description = "纬度")
    private BigDecimal latitude;
    
    @Schema(description = "经度")
    private BigDecimal longitude;
    
    @Schema(description = "酒店星级")
    private Integer starLevel;
    
    @Schema(description = "联系电话")
    private String phone;
    
    @Schema(description = "评分")
    private BigDecimal rating;

    
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
    
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
    
//    @Schema(description = "宠物政策信息")
//    private PetPolicyVO petPolicy;
//
    @Schema(description = "房间类型列表")
    private List<RoomTypeVO> roomCategories;
    
    @Schema(description = "距离（米）")
    private Double distance;
}