package com.petlife.life.front.module.shop.module_order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.shop.module_order.domain.entity.UserAddressEntity;
import com.petlife.life.front.module.shop.module_order.domain.form.UserAddressAddForm;
import com.petlife.life.front.module.shop.module_order.domain.form.UserAddressListForm;
import com.petlife.life.front.module.shop.module_order.domain.form.UserAddressUpdateForm;
import com.petlife.life.front.module.shop.module_order.domain.vo.UserAddressListVO;

public interface IUserAddressManageService extends IService<UserAddressEntity> {

    //添加用户地址
    ResponseDTO<String> addUserAddress(UserAddressAddForm userAddressAddForm);

    //删除用户地址
    ResponseDTO<String> deleteUserAddress(String addressId);

    //修改用户地址
    ResponseDTO<String> updateUserAddress(UserAddressUpdateForm userAddressUpdateForm);

    //获取用户地址详情
    ResponseDTO<UserAddressListVO> getAddressDetail(String addressId);

    //获取用户地址列表
    ResponseDTO<PageResult<UserAddressListVO>> getPageUserAddressList(UserAddressListForm userAddressListForm);

    //获取用户默认地址
    ResponseDTO<UserAddressListVO> getDefaultAddress();

    //设置用户默认地址
    ResponseDTO<String> setDefaultAddress(String addressId);
}
