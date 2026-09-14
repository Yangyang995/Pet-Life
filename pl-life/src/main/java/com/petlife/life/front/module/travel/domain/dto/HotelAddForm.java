package com.petlife.life.front.module.travel.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 酒店添加表单
 */
@Data
@Schema(description = "酒店添加表单")
public class HotelAddForm {

    /**
     * 酒店名称
     */
    @NotBlank(message = "酒店名称不能为空")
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
    @NotNull(message = "是否允许带宠物不能为空")
    @Schema(description = "是否允许带宠物")
    private Integer isPetFriendly;

    @Schema(description = "如果是宠物友好酒店则添加宠物政策")
    private PetPolicyDTO petPolicy;

    /**
     * 省份
     */
    @NotBlank(message = "省份不能为空")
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

}