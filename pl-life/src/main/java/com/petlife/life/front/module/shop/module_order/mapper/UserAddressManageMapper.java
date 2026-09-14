package com.petlife.life.front.module.shop.module_order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petlife.life.front.module.shop.module_order.domain.entity.UserAddressEntity;
import com.petlife.life.front.module.shop.module_order.domain.form.UserAddressListForm;
import com.petlife.life.front.module.shop.module_order.domain.form.UserAddressUpdateForm;
import com.petlife.life.front.module.shop.module_order.domain.vo.UserAddressListVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserAddressManageMapper extends BaseMapper<UserAddressEntity> {

    // 删除地址
    @Update("update user_address set is_deleted = 1, delete_time = now(),is_default = 0 where id = #{addressId}")
    int deleteAddressById(String addressId);

    // 修改地址
    int updateAddress(UserAddressUpdateForm userAddressUpdateForm, Long userId);

    // 用户获取地址列表
    IPage<UserAddressListVO> getListUserAddress(Page<UserAddressListVO> page, UserAddressListForm userAddressListForm, Long userId);

    // 修改地址类型
    @Update("update user_address set is_default = #{level} where id = #{addressId}")
    int updateAddressType(String addressId, int level);
}
