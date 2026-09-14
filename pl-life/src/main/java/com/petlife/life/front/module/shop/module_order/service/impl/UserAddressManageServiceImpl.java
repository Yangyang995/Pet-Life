package com.petlife.life.front.module.shop.module_order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.life.front.module.shop.module_order.domain.entity.UserAddressEntity;
import com.petlife.life.front.module.shop.module_order.domain.form.UserAddressAddForm;
import com.petlife.life.front.module.shop.module_order.domain.form.UserAddressListForm;
import com.petlife.life.front.module.shop.module_order.domain.form.UserAddressUpdateForm;
import com.petlife.life.front.module.shop.module_order.domain.vo.UserAddressListVO;
import com.petlife.life.front.module.shop.module_order.enums.DefaultAddressEnum;
import com.petlife.life.front.module.shop.module_order.mapper.UserAddressManageMapper;
import com.petlife.life.front.module.shop.module_order.service.IUserAddressManageService;
import com.petlife.life.front.module.shop.module_product.domain.vo.ProductPageVO;
import com.petlife.life.front.module.user.domain.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Objects;

import static com.petlife.base.common.code.ShopErrorCode.*;
import static com.petlife.base.common.code.UserErrorCode.LOGIN_STATE_INVALID;
import static com.petlife.base.common.util.PageUtil.convert2PageResult;
import static com.petlife.base.common.util.RegexUtils.isPhoneInvalid;
import static com.petlife.life.front.module.shop.module_order.enums.DefaultAddressEnum.DEFAULT;
import static com.petlife.life.front.module.shop.module_order.enums.DefaultAddressEnum.NOT_DEFAULT;

/**
 * <p>
 * UserAddressManageServiceImpl
 * </p>
 *
 * @author han
 * @Date 2026/3/26 17:38
 */
@Service
@RequiredArgsConstructor
public class UserAddressManageServiceImpl extends ServiceImpl<UserAddressManageMapper, UserAddressEntity> implements IUserAddressManageService {

    private final UserAddressManageMapper userAddressManageMapper;

    /*
     * 用户添加收货地址
     * 每个用户最多可以添加 50 个地址
     * 如果设置默认地址，需要先将其他地址的默认标志取消
     * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> addUserAddress(UserAddressAddForm userAddressAddForm) {
        // 校验用户是否已登录
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }

        // 校验收货人姓名和手机号
        if (!StringUtils.hasText(userAddressAddForm.getReceiverName())) {
            return ResponseDTO.fail("收货人姓名不能为空");
        }
        if (!StringUtils.hasText(userAddressAddForm.getReceiverPhone())) {
            return ResponseDTO.fail("收货人手机号不能为空");
        }
        // 校验手机号格式
        if (isPhoneInvalid(userAddressAddForm.getReceiverPhone())) {
            return ResponseDTO.fail("收货人手机号格式不正确");
        }
        // 校验省市区
        if (!StringUtils.hasText(userAddressAddForm.getProvince()) ||
                !StringUtils.hasText(userAddressAddForm.getCity()) ||
                !StringUtils.hasText(userAddressAddForm.getDistrict())
               // || !StringUtils.hasText(userAddressAddForm.getStreet())
        ) {
            return ResponseDTO.fail("省市区街道信息不完整");
        }
        // 校验详细地址
        if (!StringUtils.hasText(userAddressAddForm.getDetailAddress())) {
            return ResponseDTO.error(DETAIL_ADDRESS_EMPTY,DETAIL_ADDRESS_EMPTY.getMsg());
        }

        // 检查用户地址数量限制（最多 50 个）
        long count = this.count(new LambdaQueryWrapper<UserAddressEntity>()
                .eq(UserAddressEntity::getUserId, userVO.getId())
                .eq(UserAddressEntity::getIsDeleted, 0));
        if (count >= 50) {
            return ResponseDTO.error(OVER_MAX_ADDRESS,OVER_MAX_ADDRESS.getMsg());
        }

        // 处理默认地址逻辑
        DefaultAddressEnum isDefault = userAddressAddForm.getIsDefault();
        if (isDefault == DEFAULT) {
            // 如果设置为默认地址，先将该用户其他地址的默认标志取消
            userAddressManageMapper.update(null, new LambdaUpdateWrapper<UserAddressEntity>()
                    .set(UserAddressEntity::getIsDefault, 0)
                    .eq(UserAddressEntity::getUserId, userVO.getId())
                    .eq(UserAddressEntity::getIsDeleted, 0));
        }

        // 创建地址实体
        UserAddressEntity addressEntity = new UserAddressEntity();
        addressEntity.setUserId(userVO.getId())
                     .setProvince(userAddressAddForm.getProvince())
                     .setCity(userAddressAddForm.getCity())
                     .setDistrict(userAddressAddForm.getDistrict())
                     //.setStreet(userAddressAddForm.getStreet())
                     .setDetailAddress(userAddressAddForm.getDetailAddress())
                     .setReceiverName(userAddressAddForm.getReceiverName())
                     .setReceiverPhone(userAddressAddForm.getReceiverPhone())
                     .setIsDefault(isDefault != null ? isDefault : NOT_DEFAULT)
                     .setCreateTime(LocalDateTime.now())
                     .setUpdateTime(LocalDateTime.now());

        // 插入数据库
        int insert = userAddressManageMapper.insert(addressEntity);
        if (insert <= 0) {
            return ResponseDTO.error(ADDRESS_ADD_FAILED,ADDRESS_ADD_FAILED.getMsg());
        }

        return ResponseDTO.success("地址添加成功");
    }

    /*
     * 用户删除收货地址
     * 只能删除自己的地址
     * 如果删除的是默认地址，需要自动设置第一个地址为默认地址
     * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> deleteUserAddress(String addressId) {
        // 校验用户是否已登录
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }

        // 校验地址 ID 是否为空
        if (!StringUtils.hasText(addressId)) {
            return ResponseDTO.fail("地址 ID 不能为空");
        }

        // 查询地址信息
        UserAddressEntity addressEntity = userAddressManageMapper.selectById(addressId);
        if (addressEntity == null) {
            return ResponseDTO.error(ADDRESS_NOT_EXIST,ADDRESS_NOT_EXIST.getMsg());
        }

        // 校验是否为当前用户的地址
        if (!addressEntity.getUserId().equals(userVO.getId())) {
            return ResponseDTO.fail("只能删除自己的收货地址");
        }

        // 判断是否为默认地址
        boolean isDefaultAddress = addressEntity.getIsDefault() != null && addressEntity.getIsDefault() == DEFAULT;

        // 执行删除
        int delete = userAddressManageMapper.deleteAddressById(addressId);
        if (delete <= 0) {
            return ResponseDTO.error(ADDRESS_DELETE_FAILED,ADDRESS_DELETE_FAILED.getMsg());
        }

        // 如果删除的是默认地址，需要自动设置第一个地址为默认地址
        if (isDefaultAddress) {
            UserAddressEntity firstAddress = userAddressManageMapper.selectOne(
                    new LambdaQueryWrapper<UserAddressEntity>()
                            .eq(UserAddressEntity::getUserId, userVO.getId())
                            .orderByAsc(UserAddressEntity::getCreateTime)
                            .last("LIMIT 1")
            );
            if (firstAddress != null) {
                firstAddress.setIsDefault(DEFAULT);
                userAddressManageMapper.updateById(firstAddress);
            }
        }

        return ResponseDTO.success("地址删除成功");
    }

    /*
     * 用户修改收货地址
     * 只能修改自己的收货地址
     * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> updateUserAddress(UserAddressUpdateForm userAddressUpdateForm) {
        // 校验用户是否已登录
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        // 校验更改地址是否为空
        UserAddressEntity addressEntity = userAddressManageMapper.selectById(userAddressUpdateForm.getAddressId());
        if (addressEntity == null){
            return ResponseDTO.error(ADDRESS_NOT_EXIST,ADDRESS_NOT_EXIST.getMsg());
        }
        // 校验手机号格式
        if (userAddressUpdateForm.getReceiverPhone() != null && !userAddressUpdateForm.getReceiverPhone().isEmpty()) {
            if(isPhoneInvalid(userAddressUpdateForm.getReceiverPhone())) {
                return ResponseDTO.fail("收货人手机号格式不正确");
            }
        }
        // 校验用户是否有默认地址
        UserAddressEntity defaultAddress = userAddressManageMapper.selectOne(
                new LambdaQueryWrapper<UserAddressEntity>()
                        .eq(UserAddressEntity::getUserId, userVO.getId())
                        .eq(UserAddressEntity::getIsDefault, true));
        int isUpdate = 0;
        if(defaultAddress == null){
        // 校验默认地址字段是否为空
        if(userAddressUpdateForm.getIsDefault() != null && !userAddressUpdateForm.getIsDefault().getDesc().isEmpty()) {
            //将当前地址设置为默认地址
             isUpdate = userAddressManageMapper.updateAddressType(userAddressUpdateForm.getAddressId(), DEFAULT.getLevel());
        }
        } else {
            // 默认地址不为空的情况
            if(userAddressUpdateForm.getIsDefault() != null && !userAddressUpdateForm.getIsDefault().getDesc().isEmpty()){
                // 将默认地址设为普通地址
                int isUpdate2 = userAddressManageMapper.updateAddressType(String.valueOf(defaultAddress.getId()), NOT_DEFAULT.getLevel());
                if (isUpdate2 <= 0) {
                    return ResponseDTO.fail("默认地址设置为普通地址失败");
                }
                // 将当前地址设为默认地址
                 isUpdate = userAddressManageMapper.updateAddressType(userAddressUpdateForm.getAddressId(), DEFAULT.getLevel());
            }
        }
        if (isUpdate < 0) {
            return ResponseDTO.error(ADDRESS_UPDATE_FAILED,ADDRESS_UPDATE_FAILED.getMsg());
        }
        // 更新地址信息
        int update = userAddressManageMapper.updateAddress(userAddressUpdateForm, userVO.getId());

        if (update <= 0) {
            return ResponseDTO.error(ADDRESS_UPDATE_FAILED,ADDRESS_UPDATE_FAILED.getMsg());
        }

        return ResponseDTO.success("地址修改成功");
    }

    /*
    * 获取地址详情
    * */
    @Override
    public ResponseDTO<UserAddressListVO> getAddressDetail(String addressId) {
        // 校验用户是否已登录
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        // 校验地址 ID 是否为空
        if (!StringUtils.hasText(addressId)) {
            return ResponseDTO.fail("地址 ID 不能为空");
        }
        UserAddressEntity addressEntity = userAddressManageMapper.selectById(addressId);
        if (addressEntity == null) {
            return ResponseDTO.error(ADDRESS_NOT_EXIST,ADDRESS_NOT_EXIST.getMsg());
        }
        UserAddressListVO userAddressListVO = new UserAddressListVO();
        BeanUtils.copyProperties(addressEntity, userAddressListVO);

        return ResponseDTO.success(userAddressListVO);
    }

    /*
     * 分页获取用户收货地址列表
     * 支持按省市区、收货人姓名、手机号筛选
     * 按是否默认地址降序排序（默认地址在前）
     * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<PageResult<UserAddressListVO>> getPageUserAddressList(UserAddressListForm userAddressListForm) {
           // 校验用户是否已登录
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        Page<UserAddressListVO> page = new Page<>(userAddressListForm.getCurrent(),userAddressListForm.getPageSize());
        IPage<UserAddressListVO> resultPage = userAddressManageMapper.getListUserAddress(page,userAddressListForm, userVO.getId());
        if(resultPage == null){
            return ResponseDTO.ok(
                    convert2PageResult(new Page<>(userAddressListForm.getCurrent(), userAddressListForm.getPageSize()), null));
        }
        PageResult<UserAddressListVO> pageResult = PageResult.of(
                resultPage.getCurrent(),
                resultPage.getSize(),
                resultPage.getTotal(),
                resultPage.getPages(),
                resultPage.getRecords());
        return ResponseDTO.ok(pageResult);

    }


    /*
    * 获取用户默认地址
    * */
    @Override
    @Transactional
    public ResponseDTO<UserAddressListVO> getDefaultAddress() {
           // 校验用户是否已登录
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        //校验用户是否有地址信息
        long userAddressCount = userAddressManageMapper.selectCount(
                new LambdaQueryWrapper<UserAddressEntity>()
                        .eq(UserAddressEntity::getUserId, userVO.getId()));
        if (userAddressCount <= 0) {
            return ResponseDTO.fail("您当前还没有收货地址,请填写您的收货地址");
        }
           // 校验用户是否有默认地址
        UserAddressEntity defaultAddress = userAddressManageMapper.selectOne(
                new LambdaQueryWrapper<UserAddressEntity>()
                        .eq(UserAddressEntity::getUserId, userVO.getId())
                        .eq(UserAddressEntity::getIsDefault, true));
        if (defaultAddress == null) {
            return ResponseDTO.error(NO_DEFAULT_ADDRESS,NO_DEFAULT_ADDRESS.getMsg());
        }
        String addressId = String.valueOf(defaultAddress.getId());
        UserAddressListVO userAddressListVO = new UserAddressListVO();
        BeanUtils.copyProperties(defaultAddress, userAddressListVO);
        userAddressListVO.setId(addressId);
        return ResponseDTO.success(userAddressListVO);
    }

    /*
    * 用户设置默认地址
    * 默认地址只能有一个
    * 如果用户没有默认地址，设置后默认地址为当前地址
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> setDefaultAddress(String addressId) {
        // 校验用户是否已登录
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        // 校验地址 ID 是否为空
        if (!StringUtils.hasText(addressId)) {
            return ResponseDTO.fail("地址 ID 不能为空");
        }
        // 校验当前地址是否存在
        UserAddressEntity addressEntity = userAddressManageMapper.selectById(addressId);
        if (addressEntity == null) {
            return ResponseDTO.error(ADDRESS_NOT_EXIST,ADDRESS_NOT_EXIST.getMsg());
        }
        // 校验当前地址是否是默认地址
        if (addressEntity.getIsDefault() == DEFAULT) {
            return ResponseDTO.error(DEFAULT_ADDRESS_ALREADY_SET,DEFAULT_ADDRESS_ALREADY_SET.getMsg());
        }
        // 查询用户是已有默认地址
        UserAddressEntity defaultAddress = userAddressManageMapper.selectOne(
                new LambdaQueryWrapper<UserAddressEntity>()
                        .eq(UserAddressEntity::getUserId, userVO.getId())
                        .eq(UserAddressEntity::getIsDefault, true));
        if (defaultAddress != null) {
            // 如果已存在默认地址，则将默认地址设置为普通
            defaultAddress.setIsDefault(NOT_DEFAULT);
            int isUpdate = userAddressManageMapper.updateAddressType(String.valueOf(defaultAddress.getId()), NOT_DEFAULT.getLevel());
            if (isUpdate <= 0) {
                return ResponseDTO.error(DEFAULT_ADDRESS_CANCEL_FAILED, DEFAULT_ADDRESS_CANCEL_FAILED.getMsg());
            }
        }
        // 将当前地址设置为默认地址
        addressEntity.setIsDefault(DEFAULT);
        int isUpdate = userAddressManageMapper.updateAddressType(addressId,DEFAULT.getLevel());
        if (isUpdate <= 0) {
            return ResponseDTO.error(DEFAULT_ADDRESS_SET_FAILED,DEFAULT_ADDRESS_SET_FAILED.getMsg());
        }

        return ResponseDTO.success("设置默认地址成功");
    }
}
