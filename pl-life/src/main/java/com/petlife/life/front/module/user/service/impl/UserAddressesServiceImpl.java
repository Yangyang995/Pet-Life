package com.petlife.life.front.module.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.base.common.util.RegexUtils;
import com.petlife.life.front.module.user.domain.Form.UserAddressForm;
import com.petlife.life.front.module.user.domain.vo.UserAddressVO;
import com.petlife.life.front.module.user.domain.vo.UserVO;
import com.petlife.life.front.module.user.domain.entity.UserAddresses;
import com.petlife.life.front.module.user.mapper.UserAddressesMapper;
import com.petlife.life.front.module.user.service.IUserAddressesService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Primary
public class UserAddressesServiceImpl extends ServiceImpl<UserAddressesMapper, UserAddresses> implements IUserAddressesService {

    @Autowired
    private UserAddressesMapper userAddressesMapper;

    @Override
    public ResponseDTO<String> addUserAddress(UserAddressForm userAddressForm) {
        //检验用户登录状态
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.fail("请先登录！");
        }
        //校验手机号格式
        if (RegexUtils.isPhoneInvalid(userAddressForm.getPhone())) {
            return ResponseDTO.fail("手机号格式不正确！");
        }
        //判断用户是否存在默认地址
        if (userAddressForm.getIsDefault() == 0) {
            LambdaQueryWrapper<UserAddresses> queryWrapper =new LambdaQueryWrapper<>();
            queryWrapper.eq(UserAddresses::getUserId, userVO.getId())
                    .eq(UserAddresses::getIsDefault, 0)
                    .eq(UserAddresses::getStatus, 1);
            UserAddresses defaultAddress = userAddressesMapper.selectOne(queryWrapper);
            if(defaultAddress!=null){
                defaultAddress.setIsDefault(1);
                updateById(defaultAddress);
            }
        }
        //判断用户是否已存在该地址
        if (lambdaQuery().eq(UserAddresses::getUserId, userVO.getId())
                .eq(UserAddresses::getConsignee, userAddressForm.getConsignee())
                .eq(UserAddresses::getPhone, userAddressForm.getPhone())
                .eq(UserAddresses::getProvince, userAddressForm.getProvince())
                .eq(UserAddresses::getCity, userAddressForm.getCity())
                .eq(UserAddresses::getDistrict, userAddressForm.getDistrict())
                .eq(UserAddresses::getDetailAddress, userAddressForm.getDetailAddress())
                .exists()) {
            return ResponseDTO.fail("用户已存在该地址！");
        }

        UserAddresses userAddresses = new UserAddresses();
        userAddresses.setUserId(userVO.getId());
        userAddresses.setConsignee(userAddressForm.getConsignee());
        userAddresses.setPhone(userAddressForm.getPhone());
        userAddresses.setProvince(userAddressForm.getProvince());
        userAddresses.setCity(userAddressForm.getCity());
        userAddresses.setDistrict(userAddressForm.getDistrict());
        userAddresses.setDetailAddress(userAddressForm.getDetailAddress());
        userAddresses.setIsDefault(userAddressForm.getIsDefault());
        boolean save = save(userAddresses);
        return save ? ResponseDTO.ok("地址添加成功！") : ResponseDTO.fail("地址添加失败！");
    }

    @Override
    public ResponseDTO<String> updateUserAddress(Long id, UserAddressForm userAddressForm) {
        //检验用户登录状态
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.fail("请先登录！");
        }
        //校验id
        if(id==null){
            return ResponseDTO.fail("请输入正确的id！");
        }
        //校验手机号格式
        if (RegexUtils.isPhoneInvalid(userAddressForm.getPhone())) {
            return ResponseDTO.fail("手机号格式不正确！");
        }
        //根据id查询地址
        UserAddresses userAddresses = getById(id);
        if (userAddresses == null) {
            return ResponseDTO.fail("地址不存在！");
        }
        if(userAddresses.getIsDefault()!=0) {
            if(userAddressForm.getIsDefault()==0) {
                LambdaQueryWrapper<UserAddresses> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(UserAddresses::getUserId, userVO.getId())
                        .eq(UserAddresses::getIsDefault, 0)
                        .eq(UserAddresses::getStatus, 1);
                UserAddresses defaultAddress = userAddressesMapper.selectOne(queryWrapper);
                if (defaultAddress != null) {
                    defaultAddress.setIsDefault(1);
                    updateById(defaultAddress);
                }
            }
        }
        //判断用户是否已存在该地址
        if (lambdaQuery().eq(UserAddresses::getUserId, userVO.getId())
                .eq(UserAddresses::getConsignee, userAddressForm.getConsignee())
                .eq(UserAddresses::getPhone, userAddressForm.getPhone())
                .eq(UserAddresses::getProvince, userAddressForm.getProvince())
                .eq(UserAddresses::getCity, userAddressForm.getCity())
                .eq(UserAddresses::getDistrict, userAddressForm.getDistrict())
                .eq(UserAddresses::getDetailAddress, userAddressForm.getDetailAddress())
                .eq(UserAddresses::getIsDefault, userAddressForm.getIsDefault())
                .exists()) {
            return ResponseDTO.fail("用户已存在该地址！");
        }

        userAddresses.setConsignee(userAddressForm.getConsignee());
        userAddresses.setPhone(userAddressForm.getPhone());
        userAddresses.setProvince(userAddressForm.getProvince());
        userAddresses.setCity(userAddressForm.getCity());
        userAddresses.setDistrict(userAddressForm.getDistrict());
        userAddresses.setDetailAddress(userAddressForm.getDetailAddress());
        userAddresses.setIsDefault(userAddressForm.getIsDefault());
        boolean update = updateById(userAddresses);
        return update ? ResponseDTO.ok("地址更新成功！") : ResponseDTO.fail("地址更新失败！");
    }

    @Override
    public ResponseDTO<PageResult<UserAddressVO>> getUserAddresses(Long id, Integer pageNum, Integer pageSize) {
        if (id == null) {
            return ResponseDTO.fail("用户未登录");
        }
        IPage<UserAddresses> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<UserAddresses> queryWrapper =new  LambdaQueryWrapper<>();
        queryWrapper.eq(UserAddresses::getUserId, id)
                .eq(UserAddresses::getStatus, 1);
        page=userAddressesMapper.selectPage(page, queryWrapper);
        if(page.getRecords().isEmpty()){
            return ResponseDTO.okMsg("用户暂无地址！");
        }
        IPage<UserAddressVO> convert = page.convert(UserAddressVO::fromEntity);
        return ResponseDTO.ok(PageResult.of(
                convert.getCurrent(),
                convert.getSize(),
                convert.getTotal(),
                convert.getPages(),
                convert.getRecords()
        ));
    }

    @Override
    public ResponseDTO<String> deleteUserAddress(Long id) {
        //检验用户登录状态
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.fail("请先登录！");
        }
        //校验id
        if(id==null){
            return ResponseDTO.fail("请输入正确的id！");
        }
        //根据id查询地址
        UserAddresses userAddresses = getById(id);
        if (userAddresses == null) {
            return ResponseDTO.fail("地址不存在！");
        }
        //删除地址(把状态更新为0)
        userAddresses.setStatus(0);
        boolean remove = updateById(userAddresses);
        return remove ? ResponseDTO.ok("地址删除成功！") : ResponseDTO.fail("地址删除失败！");
    }

    @Override
    public ResponseDTO<UserAddressVO> getUserAddressDetail(Long id) {
        //检验用户登录状态
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.fail("请先登录！");
        }
        //校验id
        if(id==null){
            return ResponseDTO.fail("请输入正确的id！");
        }
        //根据id查询地址
        UserAddresses userAddresses = getById(id);
        if (userAddresses == null) {
            return ResponseDTO.fail("地址不存在！");
        }
        //将实体类转换为VO类
        UserAddressVO userAddressVO = UserAddressVO.fromEntity(userAddresses);
        return ResponseDTO.ok("查询成功！", userAddressVO);
    }

    @Override
    public ResponseDTO<String> setDefaultUserAddress(Long id) {
        //检验用户登录状态
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.fail("请先登录！");
        }
        //校验id
        if(id==null){
            return ResponseDTO.fail("请输入正确的id！");
        }
        //根据id查询地址
        UserAddresses userAddresses = getById(id);
        if (userAddresses == null) {
            return ResponseDTO.fail("地址不存在！");
        }
        if(userAddresses.getIsDefault()==0){
            return ResponseDTO.fail("该地址已为默认地址！");
        }
        LambdaQueryWrapper<UserAddresses> queryWrapper =new LambdaQueryWrapper<>();
        queryWrapper.eq(UserAddresses::getUserId, userVO.getId())
                .eq(UserAddresses::getIsDefault, 0)
                        .eq(UserAddresses::getStatus, 1);
        UserAddresses defaultAddress = userAddressesMapper.selectOne(queryWrapper);
        if(defaultAddress!=null){
            defaultAddress.setIsDefault(1);
            updateById(defaultAddress);
        }
        userAddresses.setIsDefault(0);
        updateById(userAddresses);
        return ResponseDTO.ok("默认地址设置成功！");
    }

    @Override
    public ResponseDTO<UserAddressVO> getDefaultUserAddress(Long id) {
        if (id == null) {
            return ResponseDTO.fail("用户未登录");
        }
        LambdaQueryWrapper<UserAddresses> queryWrapper =new LambdaQueryWrapper<>();
        queryWrapper.eq(UserAddresses::getUserId, id)
                .eq(UserAddresses::getIsDefault, 0)
                .eq(UserAddresses::getStatus, 1);
        UserAddresses defaultAddress = userAddressesMapper.selectOne(queryWrapper);
        if(defaultAddress==null){
            return ResponseDTO.fail("用户暂无默认地址！");
        }
        return ResponseDTO.ok(UserAddressVO.fromEntity(defaultAddress));
    }
}
