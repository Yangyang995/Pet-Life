package com.petlife.life.front.module.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.user.domain.Form.FosterCouponForm;
import com.petlife.life.front.module.user.domain.entity.User;
import com.petlife.life.front.module.user.domain.vo.UserListVO;

public interface IAdminService extends IService<User> {
    ResponseDTO<String> reviewAuth(Long authRecordId, String status);

    ResponseDTO<String> reviewFosterInfo(Long id, String status);

    ResponseDTO<Long> grantFosterCoupon(FosterCouponForm fosterCouponForm);

    ResponseDTO<String> banUser(Long id);

    ResponseDTO<String> unbanUser(Long id);

    ResponseDTO<PageResult<UserListVO>> getUser(Long pageNum, Long pageSize, String keyword);
}
