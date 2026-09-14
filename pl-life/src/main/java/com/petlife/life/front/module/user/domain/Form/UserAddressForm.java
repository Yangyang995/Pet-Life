package com.petlife.life.front.module.user.domain.Form;

import com.petlife.life.front.module.user.domain.entity.UserAddresses;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserAddressForm {
    private String consignee;//收货人
    private String phone;
    private String province;// 省
    private String city;// 市
    private String district;// 区县
    private String detailAddress;// 详细地址
    private Integer isDefault; // 是否为默认地址，0是1否

    public static UserAddressForm fromEntity(UserAddresses userAddresses){
        UserAddressForm userAddressForm = new UserAddressForm();
        BeanUtils.copyProperties(userAddresses, userAddressForm);
        return userAddressForm;
    }
}
