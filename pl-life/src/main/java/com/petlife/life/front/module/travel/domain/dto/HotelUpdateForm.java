package com.petlife.life.front.module.travel.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 酒店更新表单
 */
@Data
@Schema(description = "酒店更新表单")
public class HotelUpdateForm {

    /**
     * 主键ID
     */
    @NotNull(message = "酒店ID不能为空")
    @Schema(description = "主键ID")
    private Long id;


    /**
     * 酒店名称
     */
    @Schema(description = "酒店名称")
    private String name;

    /**
     * 图片URL
     */
    @Schema(description = "图片URL")
    private List<String> picture;

    /**
     * 是否允许带宠物
     */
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
     * 酒店星级
     */
    @Schema(description = "酒店星级")
    private Integer starLevel;

    /**
     * 联系电话
     */
    @Schema(description = "联系电话")
    private String phone;


    /**
     * 状态：1正常 0下架
     */
    @Schema(description = "状态：1正常 0下架")
    private Integer status;
}