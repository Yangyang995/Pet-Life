package com.petlife.life.front.module.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.base.common.util.JwtUtil;
import com.petlife.base.common.util.SensitiveDataEncryptUtil;
import com.petlife.life.front.module.foster.domain.entity.FosterProviderEntity;
import com.petlife.life.front.module.foster.service.FosterProviderService;
import com.petlife.life.front.module.user.domain.Form.FosterCouponForm;
import com.petlife.life.front.module.user.domain.entity.*;
import com.petlife.life.front.module.user.domain.vo.UserListVO;
import com.petlife.life.front.module.user.enums.reviewStatusEnum;
import com.petlife.life.front.module.user.mapper.UserMapper;
import com.petlife.life.front.module.user.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static com.petlife.base.constant.RedisKeyConst.*;

@Service
public class AdminServiceImpl extends ServiceImpl<UserMapper, User> implements IAdminService {

    private static final Logger logger = LoggerFactory.getLogger(AdminServiceImpl.class);

    @Autowired
    private IAuthRecordService authRecordService;
    @Autowired
    private IUserRoleService userRoleService;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private FosterProviderService fosterProviderService;
    @Autowired
    private IFosterCouponService fosterCouponService;
    @Autowired
    private UserMapper userMapper;



    @Override
    public ResponseDTO<String> reviewAuth(Long authRecordId, String status) {
        //校验审核状态参数
        if(status == null || (!status.equals("通过") && !status.equals("拒绝"))){
            return ResponseDTO.fail("非法审核参数");
        }
        //获取审核记录
        AuthRecord pendingRecord = authRecordService.getById(authRecordId);
        //校验审核记录是否存在
        if(pendingRecord == null || (pendingRecord.getStatus() != reviewStatusEnum.PENDING
                &&pendingRecord.getStatus()!=reviewStatusEnum.REJECT
                &&pendingRecord.getStatus()!=reviewStatusEnum.PASS)){
            return ResponseDTO.fail("审核记录不存在或已被处理！");
        }
        //更新审核记录
        pendingRecord.setStatus(status.equals("通过") ? reviewStatusEnum.PASS : reviewStatusEnum.REJECT);
        pendingRecord.setPassTime(LocalDateTime.now());
        boolean b = authRecordService.updateById(pendingRecord);

        //更新用户认证状态和身份
        //获取用户
        User user = getById(pendingRecord.getUserId());
        //获取用户身份
        LambdaQueryWrapper<UserRole> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserRole::getUserId, pendingRecord.getUserId());
        UserRole userRole = userRoleService.getOne(queryWrapper);
        if(b&&status.equals("通过")){
            user.setRealName(pendingRecord.getRealName());
            user.setIdCard(pendingRecord.getIdCard());
            userRole.setRoleId(2L);
            userRoleService.updateById(userRole);
            //更新用户信息
            updateById(user);
        }
        //清除该用户所有登陆状态的缓存
        String tokenKey  = LOGIN_USER_KEY + pendingRecord.getUserId();
        String userToken = stringRedisTemplate.opsForValue().get(tokenKey);

        //如果token存在，将其加入黑名单
        if (userToken != null && !userToken.isEmpty()) {
            try {
                //计算token剩余时间
                Date expiration = jwtUtil.extractExpiration(userToken);
                long currentTime = System.currentTimeMillis();
                long remainingTTL = expiration.getTime() - currentTime;

                //将token加入到黑名单中
                if (remainingTTL > 0) {
                    String blackListKey = TOKEN_BLACKLIST_KEY + userToken;
                    stringRedisTemplate.opsForValue().set(
                            blackListKey, "invalid", remainingTTL, TimeUnit.MILLISECONDS
                    );
                }
            } catch (Exception e) {
                //处理token解析异常
                logger.error("处理token黑名单时出错: {}", e.getMessage());
            }
        }
        //删除Redis中存储的token
        stringRedisTemplate.delete(tokenKey);
        //返回响应
        return ResponseDTO.success("审核处理成功");

    }

     @Override
    public ResponseDTO<String> reviewFosterInfo(Long id, String status) {
        if(status == null || (!status.equals("通过") && !status.equals("拒绝"))){
            return ResponseDTO.fail("非法审核参数");
        }
         FosterProviderEntity fosterProviders = fosterProviderService.getById(id);
        if(fosterProviders == null||fosterProviders.getStatus()==3){
            return ResponseDTO.fail("寄养方不存在或已被禁用!");
        }
        //更新审核记录
        fosterProviders.setStatus(status.equals("通过") ? 1 : 2);
        fosterProviders.setVerifiedTime(LocalDateTime.now());
        boolean b = fosterProviderService.updateById(fosterProviders);
        if(b){
            return ResponseDTO.success("审核处理成功");
        }
        return ResponseDTO.fail("审核处理失败");
    }

    @Override
    public ResponseDTO<Long> grantFosterCoupon(FosterCouponForm fosterCouponForm) {
        //校验优惠券信息
        if(fosterCouponForm.getTitle() == null || fosterCouponForm.getTitle().isEmpty()){
            return ResponseDTO.fail("优惠券标题不能为空");
        }
        if(fosterCouponForm.getDiscountValue() == null || fosterCouponForm.getDiscountValue().compareTo(BigDecimal.ZERO) <= 0){
            return ResponseDTO.fail("优惠金额必须大于0");
        }
        if(fosterCouponForm.getStock() == null || fosterCouponForm.getStock() <= 0){
            return ResponseDTO.fail("库存必须大于0");
        }
        if(fosterCouponForm.getBeginTime() == null || fosterCouponForm.getEndTime() == null){
            return ResponseDTO.fail("生效时间和失效时间不能为空");
        }
        if(fosterCouponForm.getBeginTime().isAfter(fosterCouponForm.getEndTime())){
            return ResponseDTO.fail("生效时间必须早于失效时间");
        }
        if(fosterCouponForm.getMinAmount() == null || fosterCouponForm.getMinAmount().compareTo(BigDecimal.ZERO) <= 0){
            return ResponseDTO.fail("最小使用金额必须大于0");
        }
        if(fosterCouponForm.getSeckillStartTime() == null || fosterCouponForm.getSeckillEndTime() == null){
            return ResponseDTO.fail("抢购开始时间和结束时间不能为空");
        }
        if(fosterCouponForm.getSeckillStartTime().isAfter(fosterCouponForm.getSeckillEndTime())){
            return ResponseDTO.fail("抢购开始时间必须早于抢购结束时间");
        }
        FosterCoupon fosterCoupon = new FosterCoupon();
        fosterCoupon.setTitle(fosterCouponForm.getTitle());
        fosterCoupon.setRules(fosterCouponForm.getRules());
        fosterCoupon.setDiscountValue(fosterCouponForm.getDiscountValue());
        fosterCoupon.setStock(fosterCouponForm.getStock());
        fosterCoupon.setBeginTime(fosterCouponForm.getBeginTime());
        fosterCoupon.setEndTime(fosterCouponForm.getEndTime());
        fosterCoupon.setMinAmount(fosterCouponForm.getMinAmount());
        fosterCoupon.setIsDeleted(0);
        fosterCoupon.setCreateTime(LocalDateTime.now());
        fosterCoupon.setUpdateTime(LocalDateTime.now());
        fosterCoupon.setSeckillStartTime(fosterCouponForm.getSeckillStartTime());
        fosterCoupon.setSeckillEndTime(fosterCouponForm.getSeckillEndTime());
        boolean b = fosterCouponService.save(fosterCoupon);
        if(!b){
            return ResponseDTO.fail("优惠券创建失败");
        }
        //将优惠券库存存储到Redis中
        stringRedisTemplate.opsForValue().set(FOSTER_COUPON_KEY+fosterCoupon.getId(), fosterCoupon.getStock().toString());
        return ResponseDTO.success("id:",fosterCoupon.getId());
    }

    @Override
    public ResponseDTO<String> banUser(Long id) {
        User user = userMapper.selectById(id);
        if(user == null){
            return ResponseDTO.fail("用户不存在");
        }
        if(user.getStatus() == 0){
            return ResponseDTO.fail("用户已被封禁");
        }
        user.setStatus(0);
        boolean b = updateById(user);
        if(b){
            return ResponseDTO.success("用户封禁成功");
        }
        return ResponseDTO.fail("用户封禁失败");
    }

    @Override
    public ResponseDTO<String> unbanUser(Long id) {
        User user = userMapper.selectById(id);
        if(user == null){
            return ResponseDTO.fail("用户不存在");
        }
        if(user.getStatus() == 1){
            return ResponseDTO.fail("用户已被解封");
        }
        user.setStatus(1);
        boolean b = updateById(user);
        if(b){
            return ResponseDTO.success("用户解封成功");
        }
        return ResponseDTO.fail("用户解封失败");
    }

    @Transactional(readOnly = true)
    @Override
    public ResponseDTO<PageResult<UserListVO>> getUser(Long pageNum, Long pageSize, String keyword) {
        Long currentUserId = UserHolder.getUser().getId();

        // 1. 初始化分页对象
        Page<UserListVO> page = new Page<>(pageNum, pageSize);

        // 2. 调用自定义XML方法（自动完成搜索+关联+状态聚合）
        page = userMapper.selectUserListWithAuthStatusByKeyword(page, currentUserId, keyword);

        // 3. 判空处理
        if (page.getRecords().isEmpty()) {
            return ResponseDTO.success(new PageResult<>());
        }

        // 4. 封装分页结果返回
        PageResult<UserListVO> pageResult = PageResult.of(
                page.getCurrent(),
                page.getSize(),
                page.getTotal(),
                page.getPages(),
                page.getRecords()
        );
        return ResponseDTO.success(pageResult);
    }

}
