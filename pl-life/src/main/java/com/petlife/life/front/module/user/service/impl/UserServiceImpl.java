package com.petlife.life.front.module.user.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.CustomPasswordEncoder;
import com.petlife.base.common.security.LoginUser;
import com.petlife.base.common.security.UserDetailsServiceImpl;
import com.petlife.base.common.security.UserHolder;
import com.petlife.base.common.util.JwtUtil;
import com.petlife.base.common.util.PasswordValidator;
import com.petlife.base.common.util.RegexUtils;
import com.petlife.base.common.util.SensitiveDataEncryptUtil;
import com.petlife.base.constant.SystemConstant;
import com.petlife.base.service.EmailService;
import com.petlife.life.front.module.foster.domain.entity.FosterProviderEntity;
import com.petlife.life.front.module.foster.mapper.FosterProviderMapper;
import com.petlife.life.front.module.shop.module_product.domain.entity.ShopEntity;
import com.petlife.life.front.module.shop.module_product.mapper.ShopMapper;
import com.petlife.life.front.module.user.domain.Form.UserAuthForm;
import com.petlife.life.front.module.user.domain.entity.AuthRecord;
import com.petlife.life.front.module.user.domain.entity.User;
import com.petlife.life.front.module.user.domain.entity.UserRole;
import com.petlife.life.front.module.user.domain.vo.*;
import com.petlife.life.front.module.user.enums.reviewStatusEnum;
import com.petlife.life.front.module.user.mapper.AuthRecordMapper;
import com.petlife.life.front.module.user.mapper.UserMapper;
import com.petlife.life.front.module.user.mapper.UserRoleMapper;
import com.petlife.life.front.module.user.service.IAuthRecordService;
import com.petlife.life.front.module.user.service.IUserService;
import com.petlife.life.front.module.file.service.MinIoService;
import jakarta.annotation.Resource;
import jakarta.mail.MessagingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.petlife.base.common.util.PasswordValidator.validate;
import static com.petlife.base.constant.RedisKeyConst.*;
import static com.petlife.base.constant.SystemConstant.USER_NICK_NAME_PREFIX;
import static com.petlife.life.front.module.user.enums.UserRoleEnum.*;

@Service
@Primary
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService{

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private EmailService emailService;
    @Autowired
    private UserDetailsServiceImpl ud;
    @Autowired
    private JwtUtil ju;
    @Autowired
    private CustomPasswordEncoder passwordEncoder;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private MinIoService minIoService;
    @Autowired
    private UserRoleMapper userRoleMapper;
    @Autowired
    private IAuthRecordService authRecordService;
    @Autowired
    private AuthRecordMapper authRecordMapper;
    @Resource
    private ShopMapper shopMapper;
    @Autowired
    private FosterProviderMapper fosterProviderMapper;


    /**
     * 发送验证码到指定邮箱
     *
     * @param email 接收验证码的邮箱地址
     * @return 响应结果，包含操作状态信息
     *         成功时返回空响应，失败时返回错误信息
     * @throws MessagingException 邮件发送异常
     */
    @Override
    public ResponseDTO<String> sendCode(String email) {
        //检验邮箱是否为空
        if(email == null|| email.isEmpty()) {
            return ResponseDTO.fail("邮箱不能为空");
        }
        //检验邮箱格式是否正确
        if(RegexUtils.isEmailInvalid(email)) {
            return ResponseDTO.fail("邮箱格式不正确");
        }
        //生成验证码
        String code = RandomUtil.randomNumbers(6);
        //将验证码存入redis
        stringRedisTemplate.opsForValue().set(LOGIN_CODE_KEY + email, code, LOGIN_CODE_TTL, TimeUnit.MINUTES);
        //发送验证码
        try {
            emailService.sendCodeEmail(email,code);
        } catch (MessagingException e) {
            return ResponseDTO.fail("验证码发送失败,请稍后重试");
        }
        return ResponseDTO.ok("验证码发送成功");
    }

    /**
     * 用户注册方法
     *
     * @param email 用户邮箱
     * @param password 用户密码
     * @param code 邮箱验证码
     * @return ResponseDTO包含token和用户ID的响应对象
     *         成功时返回token和userId，失败时返回错误信息
     */
    @Override
    public ResponseDTO<Map<String, Object>> register(String email, String password, String account,String code) {
        //判断邮箱格式是否正确
        if(RegexUtils.isEmailInvalid(email)) {
            return ResponseDTO.fail("邮箱格式不正确");
        }
        PasswordValidator.ValidationResult result = validate(password, 8, 20, true, true, true, true);
        //判断密码格式是否正确
        if(!result.isValid()) {
            return ResponseDTO.fail("密码格式不正确");
        }
        //校验账号格式是否正确
        if(RegexUtils.isAccountInvalid(account)) {
            return ResponseDTO.fail("账号格式不正确");
        }
        //校验用户的邮箱是否已注册过
        User userByEmail = lambdaQuery().eq(User::getEmail, email).one();
        if(userByEmail != null) {
            return ResponseDTO.fail("该邮箱已被注册");
        }
        //校验验证码是否正确和是否过期
        //获取缓存的验证码
        String cashCode = stringRedisTemplate.opsForValue().get(LOGIN_CODE_KEY + email);
        //校验表单验证码是否规范
        if(RegexUtils.isCodeInvalid(code)) {
            return ResponseDTO.fail("验证码格式不正确!");
        }
        //判断验证码是否过期
        if(cashCode == null) {
            return ResponseDTO.fail("验证码已过期");
        }
        //若不一致，返回错误信息
        if(!code.equals(cashCode)|| cashCode.isEmpty()) {
            return ResponseDTO.fail("验证码不正确");
        }
        //若一致,查询用户信息
        User user = lambdaQuery().eq(User::getEmail, email).one();
        //判断用户是否存在
        if(user==null){
            user = createUserWithEmail(email, password,account);
            save(user);
        }
        //生成jwt token
        UserDetails userDetails = ud.loadUserByUsername(email);
        String token = ju.generateToken(userDetails);

        //将token存入redis中
        String key = LOGIN_USER_KEY + user.getId();
        stringRedisTemplate.opsForValue().set(key, token, LOGIN_USER_TTL, TimeUnit.MINUTES);
        //给用户设置默认身份：普通用户
        UserRole userRole = new UserRole();
        userRole.setUserId(user.getId());
        userRole.setRoleId(1L);
        userRole.setCreatedAt(LocalDateTime.now());
        userRole.setUpdatedAt(LocalDateTime.now());
        userRoleMapper.insert(userRole);
        Map<String, Object> map = new HashMap<>();
        map.put("token", token);
        map.put("userId", user.getId());
        return ResponseDTO.ok(map);

    }

    private User createUserWithEmail(String email, String password, String account) {
        User user = new User();
        user.setEmail(email);
        user.setUsername(USER_NICK_NAME_PREFIX + RandomUtil.randomString(10));
        user.setPassword(passwordEncoder.encode(password));
        user.setAccount(account);
        user.setCreateAt(LocalDateTime.now());
        user.setLastLoginAt(LocalDateTime.now());
        user.setBalance(BigDecimal.ZERO);
        return user;
    }

    /**
     * 通过邮箱和密码进行用户登录
     *
     * @param email 用户邮箱地址
     * @param password 用户密码
     * @return ResponseDTO<?> 包含登录结果，成功时返回用户ID和token，失败时返回错误信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<Map<String, Object>> loginByEmail(String email, String password) {
        //校验邮箱是否为空
        if(email == null || email.isEmpty()) {
            return ResponseDTO.fail("邮箱不能为空");
        }
        //校验邮箱格式是否正确
        if(RegexUtils.isEmailInvalid(email)) {
            return ResponseDTO.fail("邮箱格式不正确");
        }
        //校验密码格式是否正确
        PasswordValidator.ValidationResult result = validate(password, 8, 20, true, true, true, true);
        if (!result.isValid()) {
            return ResponseDTO.fail("密码格式不正确！");
        }
        //判断邮箱是否在数据库中
        User user = lambdaQuery().eq(User::getEmail, email).one();
        if(user== null) {
            return ResponseDTO.fail("该邮箱还未注册,请注册后再登陆");
        }
        //校验密码是否正确
        UserDetails userDetails = ud.loadUserByUsername(email);
        if(!passwordEncoder.matches(password, userDetails.getPassword())) {
            return ResponseDTO.fail("密码错误");
        }
        //用户认证信息
        Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);//将认证信息存入SecurityContextHolder
        //获取用户基本信息
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        //生成token
        String token = ju.generateToken(userDetails);
//        //更新时间
//        user.setLastLoginAt(LocalDateTime.now());
//        userMapper.updateById(user);
        // 将token存入Redis中，key格式为LOGIN_USER_KEY + 用户ID
        String key = LOGIN_USER_KEY + loginUser.getId();
        stringRedisTemplate.opsForValue().set(key, token, LOGIN_USER_TTL, TimeUnit.MINUTES);

        Map<String, Object> res = new HashMap<>();

        LambdaQueryWrapper<UserRole>queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserRole::getUserId, loginUser.getId());
        UserRole userRole = userRoleMapper.selectOne(queryWrapper);
        //判断用户是否存在
        if(userRole == null) {
            return ResponseDTO.fail("用户角色不存在");
        }
        //设置用户id信息
        UserInfo userInfo = new UserInfo();
        userInfo.setUserId(loginUser.getId().toString());

        if(userRole.getRoleId().equals(REGULAR_USER.getValue())) {
            getUserLoginInfo(userRole,res,userInfo);
            res.put("shopInfo","暂无任何商铺信息");
        } else {
            getUserLoginInfo(userRole,res,userInfo);
            getShopInfo(userRole,res,loginUser);
        }
        res.put("token", token);
        List<Long> ids = new ArrayList<>();
        LambdaQueryWrapper<FosterProviderEntity> queryWrapper1 = new LambdaQueryWrapper<>();
        queryWrapper1.eq(FosterProviderEntity::getCreateBy, user.getId());
        List<FosterProviderEntity> fosterProviderEntities = fosterProviderMapper.selectList(queryWrapper1);
        if(fosterProviderEntities == null || fosterProviderEntities.isEmpty()) {
            res.put("fosterProviderIds",new ArrayList<>());
        }
        if (fosterProviderEntities != null && !fosterProviderEntities.isEmpty()) {
            for (FosterProviderEntity fosterProviderEntity : fosterProviderEntities) {
                ids.add(fosterProviderEntity.getId());
            }
        }
        res.put("fosterProviderIds",ids);
        return ResponseDTO.ok(res);
    }

    /**
     * 通过账号密码登录
     * @param account 用户账号，需要进行格式验证
     * @param password 用户密码，需要进行格式和正确性验证
     * @return ResponseDTO<?> 包含用户ID和Token的响应对象，登录成功时返回用户ID和Token，
     *         失败时返回相应的错误信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<Map<String, Object>> loginByAccount(String account, String password) {
        //校验账号格式是否正确
        if(RegexUtils.isAccountInvalid(account)) {
            return ResponseDTO.fail("账号格式不正确");
        }
        //校验密码格式是否正确
        PasswordValidator.ValidationResult result = validate(password, 8, 20, true, true, true, true);
        if (!result.isValid()) {
            return ResponseDTO.fail("密码格式不正确！");
        }
        //判断账号是否在数据库中
        User user = lambdaQuery().eq(User::getAccount, account).one();
        if(user == null) {
            return ResponseDTO.fail("该账号还未注册,请注册后再登陆");
        }
        //校验密码是否正确
        UserDetails userDetails = ud.loadUserByUsername(user.getEmail());
        if(!passwordEncoder.matches(password, userDetails.getPassword())) {
            return ResponseDTO.fail("密码错误");
        }
        //用户认证信息
        Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);//将认证信息存入SecurityContextHolder
        //获取用户基本信息
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        //生成token
        String token = ju.generateToken(userDetails);
        //更新时间
        user.setLastLoginAt(LocalDateTime.now());
        userMapper.updateById(user);
        // 将token存入Redis中，key格式为LOGIN_USER_KEY + 用户ID
        String key = LOGIN_USER_KEY + loginUser.getId();
        stringRedisTemplate.opsForValue().set(key, token, LOGIN_USER_TTL, TimeUnit.MINUTES);

        Map<String, Object> res = new HashMap<>();
        LambdaQueryWrapper<UserRole>queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserRole::getUserId, loginUser.getId());
        UserRole userRole = userRoleMapper.selectOne(queryWrapper);
        //判断用户是否存在
        if(userRole == null) {
            return ResponseDTO.fail("用户角色不存在");
        }
        //设置用户id信息
        UserInfo userInfo = new UserInfo();
        userInfo.setUserId(loginUser.getId().toString());

        if(userRole.getRoleId().equals(REGULAR_USER.getValue())) {
            getUserLoginInfo(userRole,res,userInfo);
            res.put("shopInfo","暂无任何商铺信息");
        } else {
            getUserLoginInfo(userRole,res,userInfo);
            getShopInfo(userRole,res,loginUser);
        }
        List<Long> ids = new ArrayList<>();
        LambdaQueryWrapper<FosterProviderEntity> queryWrapper1 = new LambdaQueryWrapper<>();
        queryWrapper1.eq(FosterProviderEntity::getCreateBy, user.getId());
        List<FosterProviderEntity> fosterProviderEntities = fosterProviderMapper.selectList(queryWrapper1);
        if(fosterProviderEntities == null || fosterProviderEntities.isEmpty()) {
            res.put("fosterProviderIds",new ArrayList<>());
        }
        if (fosterProviderEntities != null && !fosterProviderEntities.isEmpty()) {
            for (FosterProviderEntity fosterProviderEntity : fosterProviderEntities) {
                ids.add(fosterProviderEntity.getId());
            }
        }
        res.put("fosterProviderIds",ids);
        res.put("token", token);
        return ResponseDTO.ok(res);

    }
    //获取用户登录信息
    private void getUserLoginInfo(UserRole userRole,Map<String, Object> res,UserInfo userInfo) {
        if(userRole.getRoleId().equals(REGULAR_USER.getValue())) {
            userInfo.setUserRole(REGULAR_USER);
        }
        else if(userRole.getRoleId().equals(VERIFIED_USER.getValue())) {
            userInfo.setUserRole(VERIFIED_USER);
        }
        else if(userRole.getRoleId().equals(ADMIN.getValue())){
            userInfo.setUserRole(ADMIN);
        }
        res.put("userInfo",userInfo);
    }

    //获取用户商铺信息
    private void getShopInfo(UserRole userRole, Map<String, Object> res, LoginUser loginUser) {
        if(userRole.getRoleId().equals(VERIFIED_USER.getValue())) {
            LambdaQueryWrapper<ShopEntity> shopQuery = new LambdaQueryWrapper<>();
            shopQuery.select(ShopEntity::getId, ShopEntity::getShopName, ShopEntity::getStatus)
                     .eq(ShopEntity::getUserId, loginUser.getId())
                     .eq(ShopEntity::getIsDeleted, 0);
            ShopEntity userShop = shopMapper.selectOne(shopQuery);
            if(userShop != null) {
                UserShopInfo shopInfo = new UserShopInfo();
                shopInfo.setShopId(userShop.getId().toString());
                shopInfo.setShopName(userShop.getShopName());
                shopInfo.setShopStatus(userShop.getStatus().getDesc());
                res.put("shopInfo", shopInfo);
            } else {
                res.put("shopInfo", "用户暂无商铺，可前往申请");
            }
        }else if(userRole.getRoleId().equals(ADMIN.getValue())) {
            LambdaQueryWrapper<ShopEntity> shopQuery = new LambdaQueryWrapper<>();
            shopQuery.select(ShopEntity::getId, ShopEntity::getShopName, ShopEntity::getStatus)
                    .eq(ShopEntity::getUserId, loginUser.getId())
                    .eq(ShopEntity::getIsDeleted, 0);
            ShopEntity userShop = shopMapper.selectOne(shopQuery);
            if(userShop != null) {
                UserShopInfo shopInfo = new UserShopInfo();
                shopInfo.setShopId(userShop.getId().toString());
                shopInfo.setShopName(userShop.getShopName());
                shopInfo.setShopStatus(userShop.getStatus().getDesc());
                res.put("shopInfo", shopInfo);
            } else {
                res.put("shopInfo", "用户暂无商铺，可前往申请");
            }
        }
    }

    /**
     * 用户登出处理
     * 执行用户登出操作，包括：
     * 1. 校验token有效性
     * 2. 将token加入黑名单（剩余有效期内）
     * 3. 清除Redis中的用户token
     * 4. 清理安全上下文和用户持有信息
     *
     * @param token 用户登录token
     * @return 响应结果，成功或失败信息
     */
    @Override
    public ResponseDTO<String> logout(String token) {
        //校验token
        if (token == null || token.isEmpty()) {
            return ResponseDTO.fail("token不能为空");
        }
        //获取当前用户
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.fail("未登录状态无需登出");
        }
        //计算token剩余时间
        Date expiration = ju.extractExpiration(token);
        long currentTime = System.currentTimeMillis();
        long remainingTTL = expiration.getTime() - currentTime;
        //将token加入到黑名单中
        if (remainingTTL > 0) {
            String blackListKey = TOKEN_BLACKLIST_KEY + token;
            stringRedisTemplate.opsForValue().set(
                    blackListKey, "invalid", remainingTTL, TimeUnit.MILLISECONDS
            );
        }

        //清除Redis中的token
        String tokenKey = LOGIN_USER_KEY + userVO.getId();
        Boolean result = stringRedisTemplate.delete(tokenKey);

        //清除用户信息
        SecurityContextHolder.getContext().setAuthentication(null);
        UserHolder.removeUser();
        //返回结果
        if (!result) return ResponseDTO.fail("登出失败！");
        return ResponseDTO.ok("登出成功");
    }

    @Override
    public ResponseDTO<String> codeValidate(String email, String code, String token) {
        //校验邮箱格式是否正确
        if(RegexUtils.isEmailInvalid(email)) {
            return ResponseDTO.fail("邮箱格式不正确");
        }
        //获取验证码
        String cacheCode = stringRedisTemplate.opsForValue().get(LOGIN_CODE_KEY + email);
        //判断验证码是否过期
        if (cacheCode == null) {
            return ResponseDTO.fail("验证码已过期,请重新发送！");
        }
        //判断验证码是否正确
        if (!cacheCode.equals(code)) {
            return ResponseDTO.fail("验证码错误！");
        }
        //判断邮箱是否在数据库中
        User user = lambdaQuery().eq(User::getEmail, email).one();
        if(user == null) {
            return ResponseDTO.fail("该邮箱还未注册,请注册后再登陆");
        }
        //判断用户是否被禁用
        if (user.getStatus() == 0) {
            return ResponseDTO.fail("用户已被禁用,请联系客服人员！");
        }
        stringRedisTemplate.opsForValue().set(token,user.getId().toString(),LOGIN_USER_TTL, TimeUnit.MINUTES);
        //校验通过，返回成功
        return ResponseDTO.ok("验证码校验成功");
    }

    @Override
    public ResponseDTO<UserAuthDetailVO> getUserAuth(Long id) {
        if(id == null) {
            return ResponseDTO.fail("用户未登录");
        }
        //根据用户id查询认证记录
        AuthRecord authRecord = authRecordMapper.selectOne(new LambdaQueryWrapper<AuthRecord>().eq(AuthRecord::getUserId, id));
        if(authRecord == null) {
            return ResponseDTO.ok(null);
        }
        //将认证记录转换为VO对象
        UserAuthDetailVO vo = UserAuthDetailVO.fromEntity(authRecord);
        return ResponseDTO.ok(vo);

    }

    @Override
    public ResponseDTO<String> updateUserAuth(Long id, UserAuthForm userAuthForm) {
        LambdaQueryWrapper<AuthRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AuthRecord::getUserId, id);
        AuthRecord authRecord = authRecordMapper.selectOne(queryWrapper);
        if(authRecord == null) {
            return ResponseDTO.fail("用户未认证");
        }
        //校验用户是否已认证
        if(authRecord.getStatus()==reviewStatusEnum.PENDING) {
            return ResponseDTO.fail("用户认证已提交,请耐心等待");
        }
        if(authRecord.getStatus() == reviewStatusEnum.PASS) {
            return ResponseDTO.fail("用户已认证,无需重复认证");
        }
        //将表单数据转换为实体对象
        AuthRecord record = new AuthRecord();
        record.setId(authRecord.getId());
        record.setRealName(userAuthForm.getRealName());
        record.setIdCard(userAuthForm.getIdCard());
        List<MultipartFile> otherFiles = userAuthForm.getPictureUrl();
        List<String> pictureUrl = new ArrayList<>();
        if (otherFiles != null && !otherFiles.isEmpty()) {
            for (MultipartFile file : otherFiles) {
                if (!minIoService.isAllowedFile(file, "picture")) {
                    return ResponseDTO.fail("文件格式不正确: " + file.getOriginalFilename());
                }
                if (file.getSize() > SystemConstant.MAX_PICTURE_SIZE) {
                    return ResponseDTO.fail("文件大小超出限制: " + file.getOriginalFilename());
                }
                try {
                    String uploadUrl = minIoService.uploadFile(file);
                    pictureUrl.add(uploadUrl);
                } catch (Exception e) {
                    logger.error("文件上传失败: {}", file.getOriginalFilename(), e);
                    return ResponseDTO.fail(file.getOriginalFilename() + "上传失败");
                }
            }
        }
        record.setPictureUrlList(pictureUrl);
        record.setGender(userAuthForm.getGender());
        record.setBirthday(userAuthForm.getBirthday());
        record.setAddress(userAuthForm.getAddress());
        record.setStatus(reviewStatusEnum.PENDING);
        authRecordMapper.updateById(record);
        return ResponseDTO.ok("认证信息更新成功,请耐心等待审核");
    }

     @Override
    public ResponseDTO<PageResult<UserAuthListVO>> getUnAuthUserList(Integer pageNum, Integer pageSize) {
         // 1. 构建分页对象
         Page<AuthRecord> page = new Page<>(pageNum, pageSize);
         // 2. 条件：审核状态=待审核
         LambdaQueryWrapper<AuthRecord> wrapper = new LambdaQueryWrapper<>();
         wrapper.apply("ar.status = {0}", reviewStatusEnum.PENDING);
         // 3. 连表查询
         IPage<AuthRecord> authRecordPage = authRecordMapper.selectAuthRecordWithUserStatus(page, wrapper);
         // 4. 转换为 UserAuthListVO 列表
         List<UserAuthListVO> voList = authRecordPage.getRecords().stream().map(record -> {
             UserAuthListVO vo = new UserAuthListVO();
             vo.setId(record.getId());
             vo.setRealName(record.getRealName());
             vo.setStatus(record.getStatus());
             vo.setGender(record.getGender());
             vo.setBirthday(record.getBirthday());
             vo.setAddress(record.getAddress());
             vo.setEmail(record.getEmail());
             vo.setAccount(record.getAccount());
             vo.setAvatar(record.getAvatar());
             vo.setUserName(record.getUsername());

             vo.setIsDisabled(record.getUserStatus());

             return vo;
         }).collect(Collectors.toList());

         // 5. 封装 PageResult
         PageResult<UserAuthListVO> pageResult = new PageResult<>();
         pageResult.setCurrent(authRecordPage.getCurrent()); // 当前页
         pageResult.setPageSize(authRecordPage.getSize());       // 每页条数
         pageResult.setTotal(authRecordPage.getTotal());     // 总条数
         pageResult.setPages(authRecordPage.getPages());     // 总页数
         pageResult.setList(voList);                      // 数据列表

         // 6. 封装 ResponseDTO 返回
         return ResponseDTO.ok(pageResult);
    }

    @Override
    public ResponseDTO<PageResult<UserAuthListVO>> getAuthUserList(Integer pageNum, Integer pageSize) {
        // 1. 构建分页对象
        Page<AuthRecord> page = new Page<>(pageNum, pageSize);
        // 2. 条件：审核状态=待审核
        LambdaQueryWrapper<AuthRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.apply("ar.status = {0}", reviewStatusEnum.PASS);
        // 3. 连表查询
        IPage<AuthRecord> authRecordPage = authRecordMapper.selectAuthRecordWithUserStatus(page, wrapper);
        // 4. 转换为 UserAuthListVO 列表
        List<UserAuthListVO> voList = authRecordPage.getRecords().stream().map(record -> {
            UserAuthListVO vo = new UserAuthListVO();
            vo.setId(record.getId());
            vo.setRealName(record.getRealName());
            vo.setStatus(record.getStatus());
            vo.setGender(record.getGender());
            vo.setBirthday(record.getBirthday());
            vo.setAddress(record.getAddress());
            vo.setEmail(record.getEmail());
            vo.setAccount(record.getAccount());
            vo.setAvatar(record.getAvatar());
            vo.setUserName(record.getUsername());

            vo.setIsDisabled(record.getUserStatus());

            return vo;
        }).collect(Collectors.toList());

        // 5. 封装 PageResult
        PageResult<UserAuthListVO> pageResult = new PageResult<>();
        pageResult.setCurrent(authRecordPage.getCurrent()); // 当前页
        pageResult.setPageSize(authRecordPage.getSize());       // 每页条数
        pageResult.setTotal(authRecordPage.getTotal());     // 总条数
        pageResult.setPages(authRecordPage.getPages());     // 总页数
        pageResult.setList(voList);                      // 数据列表

        // 6. 封装 ResponseDTO 返回
        return ResponseDTO.ok(pageResult);
    }

    @Transactional(readOnly = true) // 只读事务，提升性能
    @Override
    public ResponseDTO<PageResult<UserListVO>> getUserList(Integer pageNum, Integer pageSize) {
        // 1. 获取当前登录用户ID（你的原有逻辑）
        Long currentUserId = UserHolder.getUser().getId();

        // 2. 初始化分页对象
        Page<UserListVO> page = new Page<>(pageNum, pageSize);

        // 3. 调用自定义XML的查询方法（自动关联auth_record并生成statusDesc）
        page = userMapper.selectUserListWithAuthStatus(page, currentUserId);

        // 4. 判空处理
        if (page.getRecords().isEmpty()) {
            return ResponseDTO.okMsg("暂无用户信息");
        }

        // 5. 封装分页结果返回
        PageResult<UserListVO> pageResult = PageResult.of(
                page.getCurrent(),
                page.getSize(),
                page.getTotal(),
                page.getPages(),
                page.getRecords()
        );
        return ResponseDTO.ok(pageResult);
    }

    @Override
    public ResponseDTO<UserAuthDetailVO> getUserAuthDetail(Long id) {
        //根据认证记录id查询认证记录
        AuthRecord authRecord = authRecordMapper.selectById(id);
        if(authRecord == null) {
            return ResponseDTO.fail("认证记录不存在");
        }
        //将认证记录转换为VO对象
        UserAuthDetailVO vo = UserAuthDetailVO.fromEntity(authRecord);
        return ResponseDTO.ok(vo);
    }

    /**
     * 处理用户忘记密码请求
     *
     * @param password 新密码     * @param againPassword 确认新密码
     * @return 响应结果，包含操作状态和信息
     */
    @Override
    public ResponseDTO<String> forgetPassword(String password, String againPassword, String token) {        //校验输入的密码格式是否正确
        PasswordValidator.ValidationResult result = validate(password, 8, 20, true, true, true, true);
        if (!result.isValid()) {
            return ResponseDTO.fail("密码格式不正确！");
        }
        //校验确认密码是否与新密码一致
        if (!againPassword.equals(password)) {
            return ResponseDTO.fail("两次输入的密码不一致！");
        }
        //校验token是否存在
        String userId = stringRedisTemplate.opsForValue().get(token);
        if (userId == null) {
            return ResponseDTO.fail("token不存在或已过期！");
        }
        //根据token获取用户id
        Long userIdLong = Long.parseLong(userId);
        //根据用户id获取用户信息
        User user = getById(userIdLong);
        if (user == null) {
            return ResponseDTO.fail("用户不存在！");
        }
        //校验用户是否已被禁用
        if (user.getStatus() == 0) {
            return ResponseDTO.fail("该账号已被禁用,无法进行任何操作！");
        }
        user.setPassword(passwordEncoder.encode(password));
        userMapper.updateById(user);
        return ResponseDTO.ok("密码修改成功！请尝试重新登录");
    }

    /**
     * 修改用户密码
     *
     * 该方法用于修改已登录用户的密码，需要验证邮箱验证码和旧密码的正确性
     *
     * @param email 用户邮箱，用于验证码校验
     * @param code 邮箱验证码
     * @param newPassword 新密码，需要符合密码复杂度要求
     * @param oldPassword 旧密码，用于身份验证
     * @return ResponseDTO 包含操作结果信息，成功返回成功消息，失败返回错误信息
     */
    @Override
    public ResponseDTO<?> changePassword(String email, String code, String newPassword, String oldPassword) {
        //校验登录状态
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.fail("请先登录！");
        }
        User user = getById(userVO.getId());
        //判断用户是否存在
        if (user == null) {
            return ResponseDTO.fail("用户不存在！");
        }
        //判断用户是否被禁用
        if (user.getStatus() == 0) {
            return ResponseDTO.fail("该账号已被禁用,无法进行任何操作！");
        }
        //校验邮箱格式是否正确
        if(RegexUtils.isEmailInvalid(email)) {
            return ResponseDTO.fail("邮箱格式不正确");
        }
        //检验输入的旧密码是否正确
        if (!passwordEncoder.matches(oldPassword,user.getPassword())) {
            return ResponseDTO.fail("输入的原密码不正确！");
        }
        //校验新密码格式
        PasswordValidator.ValidationResult result = validate(newPassword, 8, 20, true, true, true, true);
        if (!result.isValid()) {
            return ResponseDTO.fail("密码格式不正确，请重新输入！");
        }
        //获取验证码
        String cacheCode = stringRedisTemplate.opsForValue().get(LOGIN_CODE_KEY + email);
        //判断验证码是否过期
        if (cacheCode == null) {
            return ResponseDTO.fail("验证码已过期,请重新发送！");
        }
        //判断验证码是否正确
        if (!cacheCode.equals(code)) {
            return ResponseDTO.fail("验证码错误！");
        }
        //更改密码
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdateAt(LocalDateTime.now());
        updateById(user);

        //清除验证码
        stringRedisTemplate.delete(LOGIN_CODE_KEY + user.getEmail());

        return ResponseDTO.ok("密码修改成功！");
    }

    /**
     * 更新用户基本信息
     *
     * @return 包含操作结果的ResponseDTO对象
     *         成功时返回成功消息，失败时返回对应的错误信息
     */
    @Override
    public ResponseDTO<String> updateUserInfo(String userName, String phone, Integer gender, Date birthday) {
        //检验用户登录状态

        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.fail("请先登录！");
        }
        //校验用户是否存在
        User user = getById(userVO.getId());
        if (user == null) {
            return ResponseDTO.fail("用户不存在！");
        }
        //校验用户是否被禁用
        if (user.getStatus() == 0) {
            return ResponseDTO.fail("该账号已被禁用,无法进行任何操作！");
        }
        //校验手机号格式
        if (RegexUtils.isPhoneInvalid(phone)) {
            return ResponseDTO.fail("手机号格式不正确！");
        }
        //判断用户名在数据库中是否存在
        if (lambdaQuery().ne(User::getId, user.getId()).eq(User::getUsername, userName).exists()) {
            return ResponseDTO.fail("用户名已存在！");
        }
        //判断手机号在数据库中是否存在
        if(lambdaQuery().ne(User::getId, user.getId()).eq(User::getPhone, phone).exists()) {
            return ResponseDTO.fail("手机号已存在！");
        }
        //更新用户信息
        user.setUsername(userName);
        user.setPhone(phone);
        user.setGender(gender);
        java.util.Date utilDate = birthday; // 源对象（util.Date）
        java.sql.Date sqlDate = new java.sql.Date(utilDate.getTime()); // 正确转换
        user.setBirthday(sqlDate);
        return updateById(user)? ResponseDTO.ok("用户信息更新成功！") : ResponseDTO.fail("用户信息更新失败！");

    }

    /**
     * 更新用户头像
     *
     * 该方法用于处理用户头像更新请求，包含以下步骤：
     * 1. 验证用户登录状态和账号状态
     * 2. 校验头像文件的格式和大小
     * 3. 上传头像文件到MinIO存储
     * 4. 更新用户头像URL到数据库
     *
     * @param avatarUrl 用户上传的头像文件，支持MultipartFile格式
     * @return ResponseDTO 包含操作结果信息
     *         成功时返回"头像上传成功！"，失败时返回相应的错误信息
     */
    @Override
    public ResponseDTO<String> updateUserAvatar(MultipartFile avatarUrl) {
        //检验用户登录状态
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.fail("请先登录！");
        }
        Long userId = userVO.getId();
        if (userId == null) {
            return ResponseDTO.fail("用户ID不存在，请重新登录！");
        }
        //校验用户是否存在
        User user = getById(userId);
        if (user == null) {
            return ResponseDTO.fail("用户不存在！");
        }
        //校验用户是否被禁用
        if (user.getStatus() == 0) {
            return ResponseDTO.fail("该账号已被禁用,无法进行任何操作！");
        }

        // ===================== 修复 1：强制必须传文件 =====================
        if (avatarUrl == null || avatarUrl.isEmpty()) {
            return ResponseDTO.fail("请选择头像图片！"); // 不传直接报错
        }

        // ===================== 修复 2：文件合法校验 =====================
        if (!minIoService.isAllowedFile(avatarUrl, "picture")) {
            return ResponseDTO.fail("文件格式不正确！");
        }
        if (avatarUrl.getSize() > SystemConstant.MAX_PICTURE_SIZE) {
            return ResponseDTO.fail("文件大小超出限制！");
        }

        // ===================== 修复 3：上传 + 异常必须打印 =====================
        try {
            // 上传到 MinIO
            String newAvatarUrl = minIoService.uploadFile(avatarUrl);
            System.out.println("MinIO上传成功，地址：" + newAvatarUrl); // 看控制台！

            // 更新数据库
            user.setAvatar(newAvatarUrl);
            boolean updateSuccess = updateById(user);

            if (!updateSuccess) {
                minIoService.deleteFile(newAvatarUrl);
                return ResponseDTO.fail("数据库更新头像失败！");
            }

            // 更新缓存
            userVO.setAvatar(newAvatarUrl);
            UserHolder.saveUser(userVO);

            return ResponseDTO.ok("头像上传成功！");

        } catch (Exception e) {
            // ===================== 修复 4：必须打印异常 =====================
            e.printStackTrace();  // 控制台会显示真实错误！
            return ResponseDTO.fail("头像上传失败：" + e.getMessage());
        }
    }
    @Override
public ResponseDTO<String> userAuth(UserAuthForm userAuthForm) {
        //获取当前登录用户
        UserVO userVO = UserHolder.getUser();
        //判断用户是否登录
        if (userVO == null) {
            return ResponseDTO.fail("用户未登录！");
        }
        //判断表单是否为空
        if (userAuthForm.getRealName() == null || userAuthForm.getIdCard() == null) {
            return ResponseDTO.fail("真实姓名和身份证号不能为空");
        }
        //校验图片资料是否为空
        List<MultipartFile> otherFiles = userAuthForm.getPictureUrl();
        if (otherFiles == null || otherFiles.isEmpty()) {
            return ResponseDTO.fail("请上传必要的认证资料");
        }
        if(userAuthForm.getGender() == null || userAuthForm.getBirthday() == null || userAuthForm.getAddress() == null) {
            return ResponseDTO.fail("请填写完整的认证信息");
        }
        //校验用户身份证格式
        if (RegexUtils.isIdCardInvalid(userAuthForm.getIdCard())) {
            return ResponseDTO.fail("身份证格式错误");
        }
        //校验用户账号状态
        if (userVO.getStatus() == 0) {
            return ResponseDTO.fail("您的账号已被禁用,请联系管理员！");
        }
        //判断用户是否已经有待认证的身份
        LambdaQueryWrapper<AuthRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AuthRecord::getUserId, userVO.getId());
        AuthRecord authRecord = authRecordService.getOne(queryWrapper);
        if (authRecord != null &&
                (authRecord.getStatus() == reviewStatusEnum.PENDING ||
                        authRecord.getStatus() == reviewStatusEnum.PASS)) {
            return ResponseDTO.fail("不能重复提交申请！");
        }
        //创建认证申请记录
        AuthRecord newAuthRecord = new AuthRecord();
        List<String> pictureUrl = new ArrayList<>();
        if (otherFiles != null && !otherFiles.isEmpty()) {
            for (MultipartFile file : otherFiles) {
                if (!minIoService.isAllowedFile(file, "picture")) {
                    return ResponseDTO.fail("文件格式不正确: " + file.getOriginalFilename());
                }
                if (file.getSize() > SystemConstant.MAX_PICTURE_SIZE) {
                    return ResponseDTO.fail("文件大小超出限制: " + file.getOriginalFilename());
                }
                try {
                    String uploadUrl = minIoService.uploadFile(file);
                    pictureUrl.add(uploadUrl);
                } catch (Exception e) {
                    logger.error("文件上传失败: {}", file.getOriginalFilename(), e);
                    return ResponseDTO.fail(file.getOriginalFilename() + "上传失败");
                }
            }
        }
        newAuthRecord.setUserId(userVO.getId());
        newAuthRecord.setRealName(userAuthForm.getRealName());
        newAuthRecord.setIdCard(SensitiveDataEncryptUtil.encrypt(userAuthForm.getIdCard()));
        newAuthRecord.setStatus(reviewStatusEnum.PENDING);
        newAuthRecord.setPictureUrlList(pictureUrl);
        newAuthRecord.setPendTime(LocalDateTime.now());
        newAuthRecord.setGender(userAuthForm.getGender());
        newAuthRecord.setBirthday(userAuthForm.getBirthday());
        newAuthRecord.setAddress(userAuthForm.getAddress());
        User user = userMapper.selectById(userVO.getId());
        newAuthRecord.setUsername(user.getUsername());
        newAuthRecord.setEmail(user.getEmail());
        newAuthRecord.setAccount(user.getAccount());
        newAuthRecord.setAvatar(user.getAvatar());
        //保存认证记录
        return authRecordService.save(newAuthRecord) ?
                ResponseDTO.ok("认证申请已提交，请等待审核") :
                ResponseDTO.fail("提交失败");
    }

    @Override
    public ResponseDTO<String> topUp(Long id, BigDecimal amount) {
        //判断用户是否登录
        if (id == null) {
            return ResponseDTO.fail("用户未登录！");
        }
        //判断充值金额是否合法
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseDTO.fail("充值金额必须大于0！");
        }
        //判断用户是否存在
        User user = getById(id);
        if (user == null) {
            return ResponseDTO.fail("用户不存在！");
        }
        //更新用户余额
        user.setBalance(user.getBalance().add(amount));
        return updateById(user) ? ResponseDTO.ok("充值成功！") : ResponseDTO.fail("充值失败！");
    }

    @Override
    public ResponseDTO<BigDecimal> searchBalance(Long id) {
        //判断用户是否登录
        if (id == null) {
            return ResponseDTO.fail("用户未登录！");
        }
        //判断用户是否存在
        User user = getById(id);
        if (user == null) {
            return ResponseDTO.fail("用户不存在！");
        }
        return ResponseDTO.ok(user.getBalance());
    }

    @Override
    public ResponseDTO<Map<String, Object>> getUserInfo(Long userId) {
        if (userId == null) {
            return ResponseDTO.fail("用户ID不能为空！");
        }
        //判断用户是否存在
        User user = getById(userId);
        if (user == null) {
            return ResponseDTO.fail("用户不存在！");
        }
        Map<String, Object> map = new HashMap<>();
        UserVO userVO = UserVO.convertFromUser(user);
        map.put("userVO", userVO);
        LambdaQueryWrapper<UserRole> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserRole::getUserId, userId);
        UserRole userRole = userRoleMapper.selectOne(queryWrapper);
        if (userRole == null) {
            return ResponseDTO.fail("用户角色不存在！");
        }
        if (userRole.getRoleId() == 1) {
            map.put("identity", "普通用户");
        } else if (userRole.getRoleId() == 2) {
            map.put("identity", "认证用户");
        }else if (userRole.getRoleId() == 3) {
            map.put("identity", "管理员");
        }
        return ResponseDTO.ok(map);
    }


}
