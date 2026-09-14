package com.petlife.life.front.module.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.user.domain.Form.UserAuthForm;
import com.petlife.life.front.module.user.domain.entity.User;
import com.petlife.life.front.module.user.domain.vo.UserAuthDetailVO;
import com.petlife.life.front.module.user.domain.vo.UserAuthListVO;
import com.petlife.life.front.module.user.domain.vo.UserListVO;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

public interface IUserService extends IService<User> {

    ResponseDTO<String> sendCode(String email);

    ResponseDTO<Map<String, Object>> register(String email, String password, String account, String code);

    ResponseDTO<Map<String, Object>> loginByEmail(String email, String password);

    ResponseDTO<Map<String, Object>> loginByAccount(String account, String password);

    ResponseDTO<String> logout(String token);

    ResponseDTO<String> forgetPassword(String password, String againPassword, String token);

    ResponseDTO<?> changePassword(String email, String code, String newPassword, String oldPassword);

    ResponseDTO<String> updateUserInfo(String userName, String phone, Integer gender, Date birthday);

    ResponseDTO<String> updateUserAvatar(MultipartFile avatarUrl);

    ResponseDTO<String> userAuth(UserAuthForm userAuthForm);

    ResponseDTO<String> topUp(Long id, BigDecimal amount);

    ResponseDTO<BigDecimal> searchBalance(Long id);

    ResponseDTO<Map<String, Object>> getUserInfo(Long userId);

    ResponseDTO<String> codeValidate(String email, String code, String token);

    ResponseDTO<UserAuthDetailVO> getUserAuth(Long id);

    ResponseDTO<String> updateUserAuth(Long id, UserAuthForm userAuthForm);
    
    ResponseDTO<PageResult<UserAuthListVO>> getUnAuthUserList(Integer pageNum, Integer pageSize);

    ResponseDTO<UserAuthDetailVO> getUserAuthDetail(Long id);

    ResponseDTO<PageResult<UserAuthListVO>> getAuthUserList(Integer pageNum, Integer pageSize);

    ResponseDTO<PageResult<UserListVO>> getUserList(Integer pageNum, Integer pageSize);
}
