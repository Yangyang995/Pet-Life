package com.petlife.life.front.module.user.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.life.front.module.foster.domain.entity.FosterProviderEntity;
import com.petlife.life.front.module.foster.mapper.FosterProviderMapper;
import com.petlife.life.front.module.user.domain.Form.AdditionalServicesForm;
import com.petlife.life.front.module.user.domain.Form.FosterSearchForm;
import com.petlife.life.front.module.user.domain.Form.FosterServicesForm;
import com.petlife.life.front.module.user.domain.entity.FosterAdditionalServices;
import com.petlife.life.front.module.user.domain.entity.FosterOrders;
import com.petlife.life.front.module.user.domain.entity.FosterServices;
import com.petlife.life.front.module.user.domain.vo.AdditionalServicesVO;
import com.petlife.life.front.module.user.domain.vo.FosterServicesDetailVO;
import com.petlife.life.front.module.user.domain.vo.FosterServicesVO;
import com.petlife.life.front.module.user.domain.vo.UserVO;
import com.petlife.life.front.module.user.mapper.FosterAdditionalServicesMapper;
import com.petlife.life.front.module.user.mapper.FosterOrdersMapper;
import com.petlife.life.front.module.user.mapper.FosterServicesMapper;
import com.petlife.life.front.module.user.service.IFosterServicesService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

import static com.petlife.base.common.util.PageUtil.convert2PageResult;

@Service
@Primary
public class FosterServicesServiceImpl extends ServiceImpl<FosterServicesMapper, FosterServices> implements IFosterServicesService {

    @Autowired
    private FosterProviderMapper fosterProviderMapper;
    @Autowired
    private FosterServicesMapper fosterServicesMapper;
    @Autowired
    private FosterOrdersMapper fosterOrdersMapper;
    @Autowired
    private FosterAdditionalServicesMapper fosterAdditionalServicesMapper;



    @Override
    public ResponseDTO<Map<String, Object>> addFosterServices(FosterServicesForm fosterServicesForm) {
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.fail("用户未登录");
        }
        //参数校验
        if (fosterServicesForm.getTitle() == null || fosterServicesForm.getTitle().isEmpty()) {
            return ResponseDTO.fail("服务标题不能为空");
        }
        if (fosterServicesForm.getDescription() == null || fosterServicesForm.getDescription().isEmpty()) {
            return ResponseDTO.fail("服务描述不能为空");
        }
        if (fosterServicesForm.getServiceType() == null) {
            return ResponseDTO.fail("服务类型不能为空");
        }
        if (fosterServicesForm.getBasePrice() == null) {
            return ResponseDTO.fail("基础价格不能为空");
        }
        if (fosterServicesForm.getPetTypes() == null || fosterServicesForm.getPetTypes().isEmpty()) {
            return ResponseDTO.fail("可接受宠物类型不能为空");
        }
        if(fosterServicesForm.getMaxPets() == null || fosterServicesForm.getMaxPets() <= 0) {
            return ResponseDTO.fail("最大寄养宠物数不能为空");
        }
        if(fosterServicesForm.getMaxWeight() == null || fosterServicesForm.getMaxWeight() <= 0) {
            return ResponseDTO.fail("最大体重限制不能为空");
        }
        LambdaQueryWrapper<FosterProviderEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FosterProviderEntity::getCreateBy, userVO.getId());
        FosterProviderEntity fosterProvider = fosterProviderMapper.selectOne(queryWrapper);
        if(fosterProvider == null) {
            return ResponseDTO.fail("用户不是寄养提供者");
        }
        // 转换为实体类
        FosterServices fosterServices = new FosterServices();
        fosterServices.setProviderId(fosterProvider.getId());
        fosterServices.setTitle(fosterServicesForm.getTitle());
        fosterServices.setDescription(fosterServicesForm.getDescription());
        fosterServices.setServiceType(fosterServicesForm.getServiceType());
        fosterServices.setBasePrice(fosterServicesForm.getBasePrice());
        fosterServices.setPetTypes(fosterServicesForm.getPetTypes());
        fosterServices.setMaxPets(fosterServicesForm.getMaxPets());
        fosterServices.setMaxWeight(fosterServicesForm.getMaxWeight());
        fosterServices.setStatus(1);
        fosterServices.setCreateTime(LocalDateTime.now());
        // 插入数据库
        boolean result = this.save(fosterServices);
        if (!result) {
            return ResponseDTO.fail("添加服务失败");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("serviceId",fosterServices.getId());
        return ResponseDTO.success(map);

    }
    @Override
    public ResponseDTO<String> addAdditionalServices(AdditionalServicesForm additionalServicesForm) {
        Long serviceId = additionalServicesForm.getServiceId();
        if(serviceId == null) {
            return ResponseDTO.fail("服务ID不能为空");
        }
        // 检查服务是否存在
        FosterServices fosterServices = this.getById(serviceId);
        if(fosterServices == null) {
            return ResponseDTO.fail("服务不存在");
        }
        // 参数校验
        if (additionalServicesForm.getTitle() == null || additionalServicesForm.getTitle().isEmpty()) {
            return ResponseDTO.fail("附加服务名称不能为空");
        }
        if (additionalServicesForm.getPrice() == null) {
            return ResponseDTO.fail("统一价格不能为空");
        }
        // 转换为实体类
        FosterAdditionalServices additionalServices = new FosterAdditionalServices();
        additionalServices.setServiceId(serviceId);
        additionalServices.setTitle(additionalServicesForm.getTitle());
        additionalServices.setPrice(additionalServicesForm.getPrice());
        additionalServices.setCreateTime(LocalDateTime.now());
        additionalServices.setUpdateTime(LocalDateTime.now());
        // 插入数据库
        int count = fosterAdditionalServicesMapper.insert(additionalServices);
        if(count <= 0) {
            return ResponseDTO.fail("添加附加服务失败");
        }
        return ResponseDTO.success("添加附加服务成功");
    }

     @Override
    public ResponseDTO<PageResult<AdditionalServicesVO>> getAdditionalServices(Long serviceId, Integer pageNum, Integer pageSize) {
        // 检查服务是否存在
        FosterServices fosterServices = this.getById(serviceId);
        if(fosterServices == null) {
            return ResponseDTO.fail("服务不存在");
        }
        Page<FosterAdditionalServices> page = new Page<>();
        LambdaQueryWrapper<FosterAdditionalServices> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FosterAdditionalServices::getServiceId, serviceId);
        // 分页查询
        Page<FosterAdditionalServices> additionalServicesPage = fosterAdditionalServicesMapper.selectPage(page, queryWrapper);
        if(additionalServicesPage.getRecords().isEmpty()) {
            return ResponseDTO.success(new PageResult<>());
        }
        IPage<AdditionalServicesVO> additionalServicesVOIPage = additionalServicesPage.convert(AdditionalServicesVO::from);
        return ResponseDTO.success(PageResult.of(
                additionalServicesVOIPage.getCurrent(),
                additionalServicesVOIPage.getSize(),
                additionalServicesVOIPage.getTotal(),
                additionalServicesVOIPage.getPages(),
                additionalServicesVOIPage.getRecords()
        ));
    }

    @Override
    public ResponseDTO<String> deleteFosterServices(Long id) {
        if(id == null) {
            return ResponseDTO.fail("服务ID不能为空");
        }
        // 检查服务是否存在
        FosterServices fosterServices = this.getById(id);
        if(fosterServices == null) {
            return ResponseDTO.fail("服务不存在");
        }
        LambdaQueryWrapper<FosterOrders> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FosterOrders::getServiceId, fosterServices.getId())
                .eq(FosterOrders::getOrderStatus,2);
        Long l = fosterOrdersMapper.selectCount(queryWrapper);
        if(l>0){
            return ResponseDTO.fail("有正在进行中的订单，不能删除");
        }
        // 删除服务
        boolean result = this.removeById(id);
        if (!result) {
            return ResponseDTO.fail("删除服务失败");
        }
        return ResponseDTO.success("删除服务成功");
    }

    @Override
    public ResponseDTO<FosterServicesDetailVO> getFosterServicesDetails(Long id) {
        if(id == null) {
            return ResponseDTO.fail("服务ID不能为空");
        }
        // 检查服务是否存在
        FosterServices fosterServices = this.getById(id);
        if(fosterServices == null) {
            return ResponseDTO.fail("服务不存在");
        }
        LambdaQueryWrapper<FosterProviderEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FosterProviderEntity::getId, fosterServices.getProviderId());
        FosterProviderEntity providerEntity = fosterProviderMapper.selectOne(queryWrapper);
        // 转换为VO类
        FosterServicesDetailVO fosterServicesDetailVO = new FosterServicesDetailVO();
        BeanUtils.copyProperties(fosterServices, fosterServicesDetailVO);
        fosterServicesDetailVO.setUserId(providerEntity.getCreateBy());
        return ResponseDTO.success(fosterServicesDetailVO);
    }

    @Override
    public ResponseDTO<String> updateFosterServices(FosterServicesForm fosterServicesForm, Long id) {
        if(id == null) {
            return ResponseDTO.fail("服务ID不能为空");
        }
        // 检查服务是否存在
        FosterServices fosterServices = this.getById(id);
        if(fosterServices == null) {
            return ResponseDTO.fail("服务不存在");
        }
        // 更新服务
        BeanUtils.copyProperties(fosterServicesForm, fosterServices);
        boolean result = this.updateById(fosterServices);
        if (!result) {
            return ResponseDTO.fail("更新服务失败");
        }
        return ResponseDTO.success("更新服务成功");
    }

    @Override
    public ResponseDTO<PageResult<FosterServicesVO>> searchFosterServices(Long providerId, Integer pageNum, Integer pageSize) {
        if (providerId == null) {
            return ResponseDTO.fail("寄养方ID不能为空");
        }

        // 1. 分页查询服务（这是 Entity 列表）
        IPage<FosterServices> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<FosterServices> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FosterServices::getProviderId, providerId)
                .eq(FosterServices::getStatus, 1);
        page = fosterServicesMapper.selectPage(page, queryWrapper);

        if (page.getRecords().isEmpty()) {
            return ResponseDTO.okMsg("不存在服务");
        }

        List<FosterServicesVO> voList = new ArrayList<>();

        for (FosterServices service : page.getRecords()) {
            FosterServicesVO vo = FosterServicesVO.fromEntity(service);

            // 统计订单数
            LambdaQueryWrapper<FosterOrders> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(FosterOrders::getServiceId, service.getId())
                    .in(FosterOrders::getOrderStatus, 1, 2);
            long saled = fosterOrdersMapper.selectCount(wrapper);

            // 计算剩余数量
            long available = service.getMaxPets() - saled;

            // 塞进 VO
            vo.setSaled(saled);
            vo.setAvailable(available);

            voList.add(vo);
        }

        // 3. 封装分页返回
        return ResponseDTO.success(PageResult.of(
                page.getCurrent(),
                page.getSize(),
                page.getTotal(),
                page.getPages(),
                voList
        ));
    }

    @Override
    public ResponseDTO<String> updateStatus(Long id, Integer status) {
        if(id == null) {
            return ResponseDTO.fail("服务ID不能为空");
        }
        // 检查服务是否存在
        FosterServices fosterServices = this.getById(id);
        if(fosterServices == null) {
            return ResponseDTO.fail("服务不存在");
        }
        // 更新服务状态
        if(status == null) {
            return ResponseDTO.fail("状态参数不能为空");
        }
        if(Objects.equals(fosterServices.getStatus(), status)) {
            return ResponseDTO.fail("状态未改变");
        }
        fosterServices.setStatus(status);
        fosterServices.setUpdateTime(LocalDateTime.now());
        boolean result = this.updateById(fosterServices);
        if (!result) {
            return ResponseDTO.fail("更新服务状态失败");
        }
        return ResponseDTO.success("更新服务状态成功");
    }

    @Override
    public ResponseDTO<PageResult<FosterServicesVO>> conditionQueryService(FosterSearchForm form, Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<FosterServices> wrapper = new LambdaQueryWrapper<>();

        // 1. 关键词（店家/宠物品种）
        if (StrUtil.isNotBlank(form.getKeyword())) {
            wrapper.like(FosterServices::getTitle, form.getKeyword()) // 匹配服务标题
                    .or()
                    .like(FosterServices::getPetTypes, form.getKeyword()); // 匹配宠物类型
        }
        //区域
        if(StrUtil.isNotEmpty(form.getProvince())) {
            LambdaQueryWrapper<FosterProviderEntity> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(FosterProviderEntity::getProvince, form.getProvince())
                    .eq(FosterProviderEntity::getStatus, 1);
            List<FosterProviderEntity> fosterProviderEntities = fosterProviderMapper.selectList(queryWrapper);
            if(!fosterProviderEntities.isEmpty()) {
                List<Long> providerIds = fosterProviderEntities.stream()
                        .map(FosterProviderEntity::getId)
                        .collect(Collectors.toList());
                wrapper.in(FosterServices::getProviderId, providerIds);
            }else {
                return ResponseDTO.ok(new PageResult<>());
            }
        }
        // 3. 寄养家庭类型
        if (CollUtil.isNotEmpty(form.getFamilyType())) {
            // 把前端选的“个人/机构”转成表中的service_type数值
            List<Integer> typeCodes = form.getFamilyType().stream()
                    .map(type -> "个人".equals(type) ? 1 : 2)
                    .collect(Collectors.toList());
            wrapper.in(FosterServices::getServiceType, typeCodes);
        }
        // 4. 宠物类型筛选
        if (CollUtil.isNotEmpty(form.getPetType())) {
            // 用 or() 包裹多个 like，实现“或”逻辑
            wrapper.and(i -> {
                for (String pet : form.getPetType()) {
                    i.like(FosterServices::getPetTypes, pet).or();
                }
            });
        }
        // 5. 价格区间
        if (form.getMinPrice() != null) {
            wrapper.ge(FosterServices::getBasePrice, form.getMinPrice());
        }
        if (form.getMaxPrice() != null) {
            wrapper.le(FosterServices::getBasePrice, form.getMaxPrice());
        }
        //6. 最低评分
        if(form.getMinScore() != null) {
            LambdaQueryWrapper<FosterProviderEntity> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.ge(FosterProviderEntity::getTotalScore, form.getMinScore())
                    .eq(FosterProviderEntity::getStatus, 1);
            List<FosterProviderEntity> fosterProviderEntities = fosterProviderMapper.selectList(queryWrapper);
            if(!fosterProviderEntities.isEmpty()) {
                List<Long> providerIds = fosterProviderEntities.stream()
                        .map(FosterProviderEntity::getId)
                        .collect(Collectors.toList());
                wrapper.in(FosterServices::getProviderId, providerIds);
            }else {
                return ResponseDTO.success(new PageResult<>());
            }
        }
        IPage<FosterServices> page = new Page<>(pageNum, pageSize);
        page = fosterServicesMapper.selectPage(page, wrapper);
        if(page.getRecords().isEmpty()) {
            return ResponseDTO.okMsg("未查询到相关服务");
        }
        IPage<FosterServicesVO> voPage = page.convert(FosterServicesVO::fromEntity);
        return ResponseDTO.success(PageResult.of(
                voPage.getCurrent(),
                voPage.getSize(),
                voPage.getTotal(),
                voPage.getPages(),
                voPage.getRecords()
        ));

    }

    @Override
    public ResponseDTO<int[]> getRecent30DaysVacancy(Long serviceId) {
        // 1. 校验服务是否存在
        FosterServices service = fosterServicesMapper.selectById(serviceId);
        if (service == null) {
            return ResponseDTO.fail("服务不存在");
        }
        // 2. 计算最近30天的日期范围（今天 ~ 30天后）
        LocalDate today = LocalDate.now();
        LocalDate endDate = today.plusDays(29); // 包含今天，共30天
        List<LocalDate> recent30Days = new ArrayList<>();
        for (int i = 0; i < 30; i++) {
            recent30Days.add(today.plusDays(i));
        }
        // 3. 查询该服务在最近30天内的已占用订单，统计每天的已预约数
        // 订单时间范围：订单的startDate ≤ 30天后 且 订单的endDate ≥ 今天（即与最近30天有交集）
        LambdaQueryWrapper<FosterOrders> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.eq(FosterOrders::getServiceId, serviceId)
                .eq(FosterOrders::getOrderStatus, 2) // 仅统计“进行中”的有效订单
                .apply("start_date <= {0} AND end_date >= {1}",
                        Date.from(endDate.atStartOfDay(ZoneId.systemDefault()).toInstant()),
                        Date.from(today.atStartOfDay(ZoneId.systemDefault()).toInstant()));
        List<FosterOrders> orders = fosterOrdersMapper.selectList(orderWrapper);
        // 4. 统计每天的已预约数量（用Map存储：日期 → 已预约数）
        Map<LocalDate, Integer> bookedCountMap = new HashMap<>();
        for (LocalDate date : recent30Days) {
            bookedCountMap.put(date, 0); // 初始化每天已预约数为0
        }
        for (FosterOrders order : orders) {
            // 订单的时间范围（转LocalDate）
            LocalDate orderStart = order.getStartDate().toInstant()
                    .atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDate orderEnd = order.getEndDate().toInstant()
                    .atZone(ZoneId.systemDefault()).toLocalDate();

            // 遍历订单覆盖的日期，累加已预约数
            LocalDate current = orderStart;
            while (!current.isAfter(orderEnd)) {
                // 仅统计在最近30天内的日期
                if (bookedCountMap.containsKey(current)) {
                    bookedCountMap.put(current, bookedCountMap.get(current) + 1);
                }
                current = current.plusDays(1);
            }
        }
        // 5. 计算每天的剩余空位，生成30天的数组
        int[] vacancyArray = new int[30];
        for (int i = 0; i < 30; i++) {
            LocalDate date = recent30Days.get(i);
            int booked = bookedCountMap.get(date);
            int remaining = service.getMaxPets() - booked;
            vacancyArray[i] = Math.max(remaining, 0); // 空位不能为负
        }

        return ResponseDTO.success(vacancyArray);
    }
}
