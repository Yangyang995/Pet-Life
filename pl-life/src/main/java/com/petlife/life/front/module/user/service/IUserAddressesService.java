package com.petlife.life.front.module.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.user.domain.Form.UserAddressForm;
import com.petlife.life.front.module.user.domain.entity.UserAddresses;
import com.petlife.life.front.module.user.domain.vo.UserAddressVO;

import java.util.List;

public interface IUserAddressesService extends IService<UserAddresses> {
    ResponseDTO<String> addUserAddress(UserAddressForm userAddressForm);

    ResponseDTO<String> updateUserAddress(Long id, UserAddressForm userAddressForm);

    ResponseDTO<PageResult<UserAddressVO>> getUserAddresses(Long id, Integer pageNum, Integer pageSize);

    ResponseDTO<String> deleteUserAddress(Long id);

    ResponseDTO<UserAddressVO> getUserAddressDetail(Long id);

    ResponseDTO<String> setDefaultUserAddress(Long id);

    ResponseDTO<UserAddressVO> getDefaultUserAddress(Long id);
}
