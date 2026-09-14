package com.petlife.life.front.module.user.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("user_addresses")
public class UserAddresses {
    private Long id;
    private Long userId;
    private String consignee;//收货人
    private String phone;
    private String province;// 省
    private String city;// 市
    private String district;// 区县
    private String detailAddress;// 详细地址
    private Integer isDefault; // 是否为默认地址，0是1否
    private Integer status; // 状态，1启用0禁用
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
