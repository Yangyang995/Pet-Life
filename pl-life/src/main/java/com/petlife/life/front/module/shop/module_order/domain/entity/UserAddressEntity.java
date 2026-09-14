package com.petlife.life.front.module.shop.module_order.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.petlife.life.front.module.shop.module_order.enums.DefaultAddressEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <p>
 * UserAddressEntity
 * </p>
 * 用户地址实体类
 * @author han
 * @Date 2026/3/26 17:36
 */
@Data
@TableName("user_address")
@Accessors(chain = true)
public class UserAddressEntity {

    @Schema(description = "用户收货地址id")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "用户id")
    private Long userId;

    @Schema(description = "收货人姓名")
    private String receiverName;

    @Schema(description = "收货人手机号")
    private String receiverPhone;

    @Schema(description = "省份")
    private String province;

    @Schema(description = "城市")
    private String city;

    @Schema(description = "区/县")
    private String district;

    @Schema(description = "街道/镇")
    private String street;

    @Schema(description = "详细地址")
    private String detailAddress;

    /*@Schema(description = "地址类型（1-家/2-公司/3-学校/4-其他）")
    private Integer addressType;*/

    @Schema(description = "是否默认地址（0-否/1-是）")
    private DefaultAddressEnum isDefault;

    @Schema(description = "逻辑删除（0-未删/1-已删）")
    private Integer isDeleted;

    @Schema(description = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    @Schema(description = "删除时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deleteTime;

}
