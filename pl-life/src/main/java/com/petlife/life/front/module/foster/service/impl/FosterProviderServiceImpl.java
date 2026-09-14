package com.petlife.life.front.module.foster.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.base.common.util.*;
import com.petlife.life.front.config.BloomFilterHelper;
import com.petlife.life.front.module.foster.domain.entity.FosterProviderEntity;
import com.petlife.life.front.module.foster.domain.form.ProviderAddForm;
import com.petlife.life.front.module.foster.domain.form.ProviderUpdateForm;
import com.petlife.life.front.module.foster.domain.query.ProviderMapQuery;
import com.petlife.life.front.module.foster.domain.query.ProviderQuery;
import com.petlife.life.front.module.foster.domain.query.ProviderQueryByRedis;
import com.petlife.life.front.module.foster.domain.vo.*;
import com.petlife.life.front.module.foster.enums.ProviderStatusEnum;
import com.petlife.life.front.module.foster.mapper.FosterProviderMapper;
import com.petlife.life.front.module.foster.service.FosterProviderService;
import com.petlife.life.front.module.pet.enums.PetTypeEnum;
import com.petlife.life.front.module.user.domain.entity.FosterServices;
import com.petlife.life.front.module.user.domain.vo.UserVO;
import com.petlife.life.front.module.user.mapper.FosterServicesMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import cn.hutool.json.JSONObject;
import org.jetbrains.annotations.NotNull;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.data.geo.Circle;
import org.springframework.data.geo.GeoResult;
import org.springframework.data.geo.GeoResults;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.petlife.base.common.consts.RedisConst.PROVIDER_ADDRESS_CACHE_KEY_PREFIX;

/**
 * 寄养方服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FosterProviderServiceImpl extends ServiceImpl<FosterProviderMapper, FosterProviderEntity> implements FosterProviderService, ApplicationContextAware {

    private final StringRedisTemplate stringRedisTemplate;

    private final RedissonClient redissonClient;

    private final CacheClient cacheClient;

    private final ObjectMapper objectMapper;

    private final SpatialDistanceUtil spatialDistanceUtil;

    private final FosterServicesMapper fosterServicesMapper;

    private  final BloomFilterHelper bloomFilterHelper;

    private final ThreadPoolTaskExecutor  threadPoolTaskExecutor;

    // Redis缓存相关常量
    private static final String PROVIDER_DETAIL_CACHE_PREFIX = "foster:provider:detail:";
    private static final String PROVIDER_PAGE_CACHE_PREFIX = "foster:provider:page:";
    private static final String PROVIDER_USER_CACHE_PREFIX = "foster:provider:user:";
    private static final String PROVIDER_MAP_CACHE_PREFIX = "foster:provider:map:";
    private static final String TOTAL_ORDERS_CACHE_PREFIX = "foster:audit:card";
    private static final long DETAIL_CACHE_EXPIRE_HOURS = 2;
    private static final long PAGE_CACHE_EXPIRE_HOURS = 1;
    private static final long USER_CACHE_EXPIRE_HOURS = 1;

    // 分布式锁相关常量
    private static final String PROVIDER_ADD_LOCK_PREFIX = "foster:provider:add:lock:";
    private static final String PROVIDER_UPDATE_LOCK_PREFIX = "foster:provider:update:lock:";
    private static final long LOCK_WAIT_TIME = 3;
    private static final long LOCK_LEASE_TIME = 10;

    // 高德地图apikey
    private static final String API_KEY = "abdcfe7d6a2e02362a01025a94e59fe6";

    @Override
    public ResponseDTO<Boolean> judgeByUserID() {
        // 获取当前登录用户ID
        UserVO user = UserHolder.getUser();
        Long userId = user.getId();

        // 判断是否已经添加过寄养方了
        boolean isExist = this.getBaseMapper().selectCount(new LambdaQueryWrapper<FosterProviderEntity>()
                .eq(FosterProviderEntity::getCreateBy, userId)) > 0;

        return ResponseDTO.success(isExist);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<Long> addProvider(ProviderAddForm addForm) throws  JsonProcessingException {
        // 获取当前登录用户ID
        UserVO user = UserHolder.getUser();
        //log.info("添加寄养方，用户ID：{}", user);
        Long userId = user.getId();

        // 是不是已经添加过寄养方了
        Long providerId = this.getBaseMapper().getProviderIdByUserId(userId);
        if (providerId != null) {
            log.error("用户ID：{} 已经添加过寄养方，寄养方ID：{}", userId, providerId);
            return ResponseDTO.fail("您已经添加过寄养方，不能重复添加");
        }



            //1.调用高德地图api获取经纬度
            //1.1拼接地址
        try {
            String address = addForm.getProvince() + addForm.getCity() + addForm.getDistrict() + addForm.getDetailAddress();
            //1.2调用高德地图api获取经纬度
            Double[] coordinates = getUserCoordinates(address);
            // 转换为实体类
            FosterProviderEntity providerEntity = new FosterProviderEntity();
            providerEntity.setLongitude(coordinates[0]);
            providerEntity.setLatitude(coordinates[1]);
            providerEntity.setCreateBy(userId);
            BeanUtils.copyProperties(addForm, providerEntity);
            providerEntity.setStatus(ProviderStatusEnum.PENDING.getValue());
            providerEntity.setCreateTime(LocalDateTime.now());
            providerEntity.setUpdateTime(LocalDateTime.now());
            providerEntity.setVerifiedTime(null);
            //插入数据库
            boolean result = this.save(providerEntity);
            // 插入布隆过滤器
            bloomFilterHelper.put(providerEntity.getId().toString());
            if (!result) {
                log.error("添加寄养方失败，用户ID：{}", 1L);
                return ResponseDTO.fail("添加寄养方失败，系统繁忙，请稍后重试");
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return ResponseDTO.okMsg("添加寄养方成功");
    }

    @Override
    public ResponseDTO<Boolean> updateProvider(ProviderUpdateForm updateForm) {

        RLock lock = redissonClient.getLock(PROVIDER_UPDATE_LOCK_PREFIX + updateForm.getId());
        try {
            boolean acquired = lock.tryLock();
            if (!acquired) {
                log.error("获取更新寄养方锁失败，寄养方ID：{}", updateForm.getId());
                return ResponseDTO.fail("更新寄养方失败，系统繁忙，请稍后重试");
            }
            // 1. 从数据库查询寄养方是否存在
            FosterProviderEntity providerEntity = this.getById(updateForm.getId());
            if (providerEntity == null ) {
                log.error("更新寄养方失败，寄养方ID不存在或已被删除：{}", updateForm.getId());
                return ResponseDTO.userErrorParam("更新寄养方失败，寄养方不存在或已");
            }
            if (!Objects.equals(providerEntity.getStatus(), ProviderStatusEnum.APPROVED.getValue())) {
                log.error("更新寄养方失败，寄养方ID：{} 不是已审核状态", updateForm.getId());
                return ResponseDTO.userErrorParam("更新寄养方失败，寄养方不是已审核状态");
            }
            if ( (updateForm.getProvince() != null && !Objects.equals(providerEntity.getProvince(), updateForm.getProvince())) ||  (updateForm.getCity()!= null && !Objects.equals(providerEntity.getCity(), updateForm.getCity()) )
                    || (updateForm.getDistrict()!= null && !Objects.equals(providerEntity.getDistrict(), updateForm.getDistrict())) ) {
                //1.调用高德地图api获取经纬度
                //1.1拼接地址
                try {
                    String address = updateForm.getProvince() + updateForm.getCity() + updateForm.getDistrict() + updateForm.getDetailAddress();
                    //1.2调用高德地图api获取经纬度
                    Double[] coordinates = getUserCoordinates(address);
                    // 转换为实体类
                    updateForm.setLongitude(coordinates[0]);
                    updateForm.setLatitude(coordinates[1]);
                    providerEntity.setLongitude(coordinates[0]);
                    providerEntity.setLatitude(coordinates[1]);
                    saveProviderToGEO(providerEntity);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
            // 2. 更新寄养方信息
            // 先更新实体对象，让TypeHandler处理pet_types字段的序列化
            if (updateForm.getCover() != null) {
                providerEntity.setCover(updateForm.getCover());
            }
            if (updateForm.getPetTypes() != null) {
                providerEntity.setPetTypes(updateForm.getPetTypes());
            }
            if (updateForm.getEnvironmentPhotos() != null) {
                providerEntity.setEnvironmentPhotos(updateForm.getEnvironmentPhotos());
            }
            if (updateForm.getQualificationPhotos() != null) {
                providerEntity.setQualificationPhotos(updateForm.getQualificationPhotos());
            }
            if (updateForm.getDescription() != null) {
                providerEntity.setDescription(updateForm.getDescription());
            }
            if (updateForm.getProvince() != null) {
                providerEntity.setProvince(updateForm.getProvince());
            }
            if (updateForm.getDistrict() != null) {
                providerEntity.setDistrict(updateForm.getDistrict());
            }
            if (updateForm.getDetailAddress() != null) {
                providerEntity.setDetailAddress(updateForm.getDetailAddress());
            }
            if (updateForm.getCity() != null) {
                providerEntity.setCity(updateForm.getCity());
            }
            if (updateForm.getName() != null) {
                providerEntity.setName(updateForm.getName());
            }
            if (updateForm.getLongitude() != null) {
                providerEntity.setLongitude(updateForm.getLongitude());
            }
            if (updateForm.getLatitude() != null) {
                providerEntity.setLatitude(updateForm.getLatitude());
            }

            // 设置状态为待审核
            providerEntity.setStatus(ProviderStatusEnum.PENDING.getValue());
            providerEntity.setUpdateTime(LocalDateTime.now());

            // 使用updateById方法，让TypeHandler正常工作
            boolean result = this.updateById(providerEntity);
            // 3. 更新缓存
            providerEntity.setId(updateForm.getId());
            CompletableFuture.runAsync(() -> {
                // 删除缓存
                cacheClient.set(PROVIDER_DETAIL_CACHE_PREFIX + updateForm.getId(), providerEntity, 30L, TimeUnit.MINUTES);
            }, threadPoolTaskExecutor);

            return ResponseDTO.okMsg("更新寄养方成功");
        } finally {
            lock.unlock();
        }

    }

    @Override
    public ResponseDTO<Boolean> deleteProvider(Long id) {
        LambdaQueryWrapper<FosterProviderEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FosterProviderEntity::getId, id);
        queryWrapper.eq(FosterProviderEntity::getStatus, ProviderStatusEnum.APPROVED.getValue());
        FosterProviderEntity fosterProviderEntity = baseMapper.selectOne(queryWrapper);
        if (fosterProviderEntity == null) {
            log.error("删除寄养方失败，寄养方ID不存在或已被删除：{}", id);
            return ResponseDTO.userErrorParam("删除寄养方失败，寄养方不存在或已被删除");
        }
        // 4. 逻辑删除寄养方
        fosterServicesMapper.deleteById(id);
        deleteProviderFromGEO(fosterProviderEntity);
        // 4. 清除缓存
        clearProviderCache();
        return ResponseDTO.okMsg("删除寄养方成功");
    }

    @Override
    public ResponseDTO<ProviderVO> getProviderById(Long id) {

        // 1. 先经过布隆过滤器的检查，判断是否存在
        if (!bloomFilterHelper.mightContain(id.toString())) {
            //log.error("获取寄养方详情失败，寄养方ID不存在：{}", id);
            return ResponseDTO.userErrorParam("获取寄养方详情失败，寄养方不存在与过滤器中");
        }
        // 2. 缓存中不存在，从数据库中查询
        ProviderVO providerVO = cacheClient.queryWithPassThrough(PROVIDER_DETAIL_CACHE_PREFIX, id, ProviderVO.class,
                (providerId)-> this.getBaseMapper().getVOById(providerId), 30L, TimeUnit.MINUTES);
        log.info("获取寄养方详情，寄养方ID：{}", providerVO);

        if (providerVO == null) {
            return ResponseDTO.userErrorParam("获取寄养方详情失败，寄养方不存在与数据库中");
        }
        return ResponseDTO.ok(providerVO);
    }



    public ResponseDTO<PageResult<ProviderListVO>> queryProviderPage(ProviderQueryByRedis query) throws JsonProcessingException {
        Long limit = query.getPageSize();
        long offset = (query.getPageNum() - 1) * limit;
        //1.创建参数对象
        RedisGeoCommands.GeoRadiusCommandArgs args = RedisGeoCommands
                .GeoRadiusCommandArgs
                .newGeoRadiusArgs() // 创建参数对象
                .includeDistance()  // 包含距离信息
                .sortAscending() // 按距离升序排序
                .limit(limit+offset);  // 限制数量
        // 2.获取寄养方的id
        Circle circle = new Circle(query.getUserLng(), query.getUserLat(), 1000 * query.getRadius());
        GeoResults<RedisGeoCommands.GeoLocation<String>> results = stringRedisTemplate
                .opsForGeo()
                .radius(PROVIDER_ADDRESS_CACHE_KEY_PREFIX, circle, args);
        // 3.判断结果是否为空
        if(results == null || results.getContent().isEmpty()){
            log.info("queryProviderPage, thread: {}", Thread.currentThread().getName());
            // 通过应用上下文获取当前bean的代理实例来调用@Async方法
            FosterProviderServiceImpl self = applicationContext.getBean(FosterProviderServiceImpl.class);
            self.saveProvidersToGEO();
            return ResponseDTO.success(PageResult.of(query.getPageNum(), query.getPageSize(), 0L, 0L,List.of()));
        }
        // 处理分页结果
        List<GeoResult<RedisGeoCommands.GeoLocation<String>>> content = results.getContent();

        if(content.size()<=offset){
            return ResponseDTO.success(PageResult.of(query.getPageNum(), query.getPageSize(), 0L, 0L,List.of()));
        }

        //log.info(results.getContent().size()+"");
        List<ProviderListVO> nearbyProviders = new ArrayList<>();
        // 4.处理分页结果
        content = content.subList((int) offset, (int) Math.min(offset + limit, content.size()));



        for (GeoResult<RedisGeoCommands.GeoLocation<String>> result : content) {
            String shopId = result.getContent().getName();
            double distance = result.getDistance().getValue();
            // 获取寄养方信息
            FosterProviderEntity provider = this.getById(shopId);
            // 转换为VO对象
            ProviderListVO vo = new ProviderListVO();
            if (provider != null && filterProvider(provider, query)) {
                BeanUtil.copyProperties(provider, vo);
                vo.setRating(provider.getTotalScore());
                vo.setAddress(provider.getDetailAddress());
                vo.setLat(provider.getLatitude());
                vo.setLng(provider.getLongitude());
                vo.setType(provider.getProviderType());

                vo.setDistance(distance / 1000); // 转换为公里
                vo.setPrice(getMinPrice(provider.getId()));
                nearbyProviders.add(vo);
            }
        }
        nearbyProviders.sort(Comparator.comparingDouble(ProviderListVO::getDistance));
        PageResult<ProviderListVO> result = PageUtil.convert2PageResult(Page.of(query.getCurrent(), query.getPageSize(), nearbyProviders.size()), nearbyProviders);
        return ResponseDTO.success(result);
    }

    @Override
    public ResponseDTO<PageResult<ProviderAdminVO>> getProviderList(ProviderQuery query) {
        String key = PROVIDER_PAGE_CACHE_PREFIX+generatePageCacheKey(query);
        log.info("status{}",query.getStatus());
        PageResult<ProviderAdminVO> result = cacheClient.queryWithPage(key, ProviderAdminVO.class,(q)-> {
                    Page<ProviderAdminVO> adminProviderList = this.getBaseMapper().getAdminProviderList(new Page<>(query.getCurrent(), query.getPageSize()), query);
                    List<ProviderAdminVO> records = adminProviderList.getRecords();
                    return  PageUtil.convert2PageResult(adminProviderList,records);
                    }, 30L, TimeUnit.MINUTES);

        return ResponseDTO.success(result);
    }

    @Override
    public ResponseDTO<FosterAuditCard> getFosterAuditCard() {
        // 1.获取寄养方审核卡片
        FosterAuditCard auditCard = this.getBaseMapper().getAuditCard();
        // 2.获取昨日订单数
        LocalDate date = LocalDate.now().minusDays(1);
        String s = stringRedisTemplate.opsForValue().get(TOTAL_ORDERS_CACHE_PREFIX+date);
        Integer yesterdayTotalOrders = Integer.parseInt(s ==null ? "0" : s);
        //log.info("yester{}S{}",yesterdayTotalOrders,s);
        // 3.计算环比
        double chainGrowth  = (auditCard.getTodayOrderCount()- yesterdayTotalOrders ) *1.0 /yesterdayTotalOrders *100;
        // 今日订单数减去昨日订单数 = 今日新增订单数
        auditCard.setTodayOrderCount(auditCard.getTodayOrderCount()- yesterdayTotalOrders);

        auditCard.setChainGrowth(Double.parseDouble(String.format("%.2f", chainGrowth)));
        return ResponseDTO.success(auditCard);

    }

    private BigDecimal getMinPrice(Long providerID){
        List<FosterServices> services = fosterServicesMapper.selectList(new QueryWrapper<FosterServices>().eq("provider_id", providerID));
        if(services.isEmpty())
            return BigDecimal.ZERO;
        return services.stream().min(Comparator.comparing(FosterServices::getBasePrice)).get().getBasePrice();
    }
    /**
     *  筛选寄养方条件
     */
     private boolean filterProvider(FosterProviderEntity provider, ProviderQueryByRedis query) {
        // 1.检查是否为指定类型的寄养方
        if (query.getProviderType() != null && provider.getProviderType() != query.getProviderType()) {
            return false;
        }
        // 2.检查评分是否符合要求
        if (query.getRatingMin() != null && provider.getTotalScore().compareTo(query.getRatingMin()) < 0) {
            return false;
        }
        // 3.检查关键词是否符合要求
         if (StringUtils.hasText(query.getKeyword()) &&
                 !StringUtils.hasText(provider.getName()) ||
                 !provider.getName().toLowerCase().contains(query.getKeyword().toLowerCase()) &&
                 !StringUtils.hasText(provider.getDescription()) ||
                 !provider.getDescription().toLowerCase().contains(query.getKeyword().toLowerCase())) {
             return false;
         }
          // 4.检查宠物类型是否符合要求
         if(StringUtils.hasText(query.getName()) &&
                 (StringUtils.hasText(provider.getName()) &&
                         !provider.getName().contains(query.getName()))) {
             return false;
         }

        return true;
     }
    /**
     * 获取用户地址的经纬度
     * @param address 用户地址
     * @return 经纬度数组 [经度, 纬度]
     */
    private Double[] getUserCoordinates(String address) throws JsonProcessingException {
        String  response= HttpClientUtil.amapGeocode(address, API_KEY);
        log.info("高德地图api返回结果：{}", response);
        //1.2解析json
        JSONObject jsonObject = objectMapper.readValue(response, JSONObject.class);

        // 检查API返回状态
        if (!"1".equals(jsonObject.get("status"))) {
            log.error("高德地图API调用失败：{}", jsonObject.get("info"));
            throw new RuntimeException("地址解析失败：" + jsonObject.get("info"));
        }

        // 获取geocodes数组的第一个元素
        List<?> geocodes = (List<?>) jsonObject.get("geocodes");
        if (geocodes == null || geocodes.isEmpty()) {
            log.error("高德地图API返回无地理编码结果");
            throw new RuntimeException("地址解析失败：未找到对应的地理位置");
        }
        log.info("高德地图API返回结果：{}", geocodes);

        Map<?, ?> firstGeocode = (Map<?, ?>) geocodes.get(0);
        log.info("经纬度字符串：{}", firstGeocode);
        String locationStr = firstGeocode.get("location").toString();
        log.info("经纬度字符串：{}", locationStr);

        // 解析经纬度字符串（格式："经度,纬度"）
        String[] coordinates = locationStr.split(",");
        if (coordinates.length != 2) {
            log.error("经纬度格式错误：{}", locationStr);
            throw new RuntimeException("地址解析失败：经纬度格式错误");
        }
        return new Double[]{Double.parseDouble(coordinates[0]), Double.parseDouble(coordinates[1])};
    }

    /**
         * 从数据库查询寄养方地图聚类数据
         */
        private Map<String, Object> queryProviderMapClustersFromDb(ProviderMapQuery query) {
            // 构建查询条件
            LambdaQueryWrapper<FosterProviderEntity> queryWrapper = buildMapQueryWrapper(query);

            // 查询寄养方列表
            List<FosterProviderEntity> providerList = this.list(queryWrapper);

            // 计算聚类数据
            Map<String, List<ProviderMapVO>> clusters = calculateClusters(providerList, query);


            return Map.of(
                    "clusters", clusters,
                    "total", providerList.size(),
                    "bounds", calculateBounds(providerList)
            );
        }

        /**
         * 构建地图查询条件
         */
        private LambdaQueryWrapper<FosterProviderEntity> buildMapQueryWrapper(ProviderMapQuery query) {
            LambdaQueryWrapper<FosterProviderEntity> queryWrapper = new LambdaQueryWrapper<>();

            // 基本条件：未删除且已审核通过
            queryWrapper.eq(FosterProviderEntity::getStatus, ProviderStatusEnum.APPROVED.getValue());

            // 地图边界条件
            if (query.getMinLng() != null && query.getMaxLng() != null &&
                    query.getMinLat() != null && query.getMaxLat() != null) {
                queryWrapper.between(FosterProviderEntity::getLongitude, query.getMinLng(), query.getMaxLng());
                queryWrapper.between(FosterProviderEntity::getLatitude, query.getMinLat(), query.getMaxLat());
            }


            // 条件查询
            if (query.getProviderType() != null) {
                queryWrapper.eq(FosterProviderEntity::getProviderType, query.getProviderType());
            }
            if (query.getCity() != null) {
                queryWrapper.eq(FosterProviderEntity::getCity, query.getCity());
            }
            if (query.getDistrict() != null) {
                queryWrapper.eq(FosterProviderEntity::getDistrict, query.getDistrict());
            }
            if (query.getPetTypes() != null && !query.getPetTypes().isEmpty()) {
                queryWrapper.and(wrapper -> {
                    for (PetTypeEnum petType : query.getPetTypes()) {
                        wrapper.like(FosterProviderEntity::getPetTypes, petType.getValue().toString());
                    }
                });
            }
            if (query.getMinScore() != null) {
                queryWrapper.ge(FosterProviderEntity::getTotalScore, query.getMinScore());
            }
            if (query.getKeyword() != null && !query.getKeyword().trim().isEmpty()) {
                String keyword = query.getKeyword().trim();
                queryWrapper.and(wrapper -> wrapper
                        .like(FosterProviderEntity::getName, keyword)
                        .or()
                        .like(FosterProviderEntity::getDescription, keyword));
            }

            return queryWrapper;
        }

        /**
         * 将实体对象转换为地图VO对象
         */
        private ProviderMapVO convertToProviderMapVO(ProviderMapQuery query,FosterProviderEntity entity) {
            ProviderMapVO vo = new ProviderMapVO();
            BeanUtil.copyProperties(entity, vo);
            // 计算距离（如果有中心点）
            if (entity.getLongitude() != null && entity.getLatitude() != null) {
                // 这里可以添加距离计算逻辑
                vo.setDistance(calculateDistance(query.getUserLng(), query.getUserLat(), entity.getLongitude(), entity.getLatitude()));
            }
            return vo;
        }

        /**
         * 计算聚类数据
         */
        private Map<String, List<ProviderMapVO>> calculateClusters(List<FosterProviderEntity> providerList, ProviderMapQuery query) {
            // 简化的聚类算法：按经纬度网格聚类
            Map<String, List<ProviderMapVO>> clusters = new HashMap<>();

            for (FosterProviderEntity entity : providerList) {
                ProviderMapVO vo = convertToProviderMapVO(query,entity);

                // 生成网格key（经纬度取小数点后2位）
                String gridKey = String.format("%.2f_%.2f",
                        entity.getLongitude(),
                        entity.getLatitude());

                clusters.computeIfAbsent(gridKey, k -> new ArrayList<>()).add(vo);
            }

        return clusters;
    }

    /**
     * 计算边界
     */
    private Map<String, Double> calculateBounds(List<FosterProviderEntity> providerList) {
        if (providerList.isEmpty()) {
            return Map.of();
        }

        Double minLng = providerList.get(0).getLongitude();
        Double maxLng = providerList.get(0).getLongitude();
        Double minLat = providerList.get(0).getLatitude();
        Double maxLat = providerList.get(0).getLatitude();

        for (FosterProviderEntity entity : providerList) {
            if (entity.getLongitude().compareTo(minLng) < 0) minLng = entity.getLongitude();
            if (entity.getLongitude().compareTo(maxLng) > 0) maxLng = entity.getLongitude();
            if (entity.getLatitude().compareTo(minLat) < 0) minLat = entity.getLatitude();
            if (entity.getLatitude().compareTo(maxLat) > 0) maxLat = entity.getLatitude();
        }

        return Map.of(
                "minLng", minLng,
                "maxLng", maxLng,
                "minLat", minLat,
                "maxLat", maxLat
        );
    }

    /**
     * 计算距离
     * @param lng1 点1经度
     * @param lat1 点1纬度
     * @param lng2 点2经度
     * @param lat2 点2纬度
     * @return 距离（公里）
     */
    private Double calculateDistance(Double lng1, Double lat1, Double lng2, Double lat2) {
        // 这里需要中心点坐标，暂时返回0
        return spatialDistanceUtil.calculateDistance(lat1, lng1, lat2, lng2);
    }


    /**
     * 生成地图查询缓存key
     */
    private String generateMapQueryCacheKey(ProviderMapQuery query) {
        return query.getMinLng() + "_" + query.getMaxLng() + "_" +
               query.getMinLat() + "_" + query.getMaxLat() + "_" +
               (query.getProviderType() != null ? query.getProviderType() : "") + "_" +
               (query.getCity() != null ? query.getCity() : "") + "_" +
               (query.getDistrict() != null ? query.getDistrict() : "") + "_" +
               (query.getKeyword() != null ? query.getKeyword() : "");
    }


    private String generatePageCacheKey(ProviderQuery query) {
        StringBuilder keyBuilder = new StringBuilder();
        keyBuilder.append(query.getPageNum())
                .append(":")
                .append(query.getPageSize())
                .append(":");
        if(query.getProviderType() != null ){
            keyBuilder.append(query.getProviderType())
                    .append(":");
        }
        if(query.getCity() != null ){
            keyBuilder.append(query.getCity())
                    .append(":");
        }
        if(query.getDistrict() != null ){
            keyBuilder.append(query.getDistrict())
                    .append(":");
        }
        if(query.getStatus() != null ){
            keyBuilder.append(query.getStatus())
                    .append(":");
        }
        if(query.getMinScore() != null ){
            keyBuilder.append(query.getMinScore())
                    .append(":");
        }
        if(query.getMaxScore() != null ){
            keyBuilder.append(query.getMaxScore())
                    .append(":");
        }
        if(query.getKeyword() != null ){
            keyBuilder.append(query.getKeyword())
                    .append(":");
        }
        keyBuilder.append(query.getCurrent());
        log.info("generatePageCacheKey:{}",keyBuilder.toString());
        return keyBuilder.toString();
    }

    /**
     * 清楚寄养方详情缓存
     */

    private void clearProviderDetailCache(Long id) {
        String cacheKey = PROVIDER_DETAIL_CACHE_PREFIX + id;
        stringRedisTemplate.delete(cacheKey);
    }

    /**
     * 清除寄养方相关缓存
     */
    private void clearProviderCache() {
        // 清除分页缓存
        Set<String> pageKeys = stringRedisTemplate.keys(PROVIDER_PAGE_CACHE_PREFIX + "*");
        if (pageKeys != null && !pageKeys.isEmpty()) {
            stringRedisTemplate.delete(pageKeys);
        }

        // 清除用户寄养方缓存
        Set<String> userKeys = stringRedisTemplate.keys(PROVIDER_USER_CACHE_PREFIX + "*");
        if (userKeys != null && !userKeys.isEmpty()) {
            stringRedisTemplate.delete(userKeys);
        }
    }

    /**
     * 保存寄养方到redis中
     * @param providerEntity 寄养方实体
     */
    private  void saveProviderToGEO(FosterProviderEntity providerEntity) {
        //获取经纬度
        Double x = providerEntity.getLongitude();
        Double y = providerEntity.getLatitude();
        //存入redis的GEo结构中
        stringRedisTemplate.opsForGeo().add(PROVIDER_ADDRESS_CACHE_KEY_PREFIX, new Point(x, y), providerEntity.getId().toString());
    }


    /**
     * 删除寄养方从redis中
     * @param providerEntity 寄养方实体
     */
    private void deleteProviderFromGEO(FosterProviderEntity providerEntity) {
        //删除redis中的GEo结构中
        stringRedisTemplate.opsForGeo().remove(PROVIDER_ADDRESS_CACHE_KEY_PREFIX, providerEntity.getId().toString());
    }



    @Override
    public ResponseDTO<Page<ProviderVO>> getProviderPage(ProviderQuery query) {
        try {


            // 生成缓存key
            String cacheKey = PROVIDER_PAGE_CACHE_PREFIX + generatePageCacheKey(query);

            // 使用缓存客户端查询分页数据
            Page<ProviderVO> providerPage = cacheClient.queryWithLogicalExpire(cacheKey, query, Page.class,
                    this::queryProviderPageFromDb, PAGE_CACHE_EXPIRE_HOURS, TimeUnit.HOURS);

            if (providerPage == null || providerPage.getRecords().isEmpty()) {
                return ResponseDTO.ok(new Page<>());
            }
            return ResponseDTO.ok(providerPage);
        } catch (Exception e) {
            log.error("查询寄养方分页列表失败，查询条件：{}", query, e);
            return ResponseDTO.fail("查询寄养方列表失败，系统繁忙，请稍后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<Boolean> verifyProvider(Long id, Integer status) {
        RLock lock = redissonClient.getLock("foster:provider:verify:lock:" + id);
        try {
            boolean acquired = lock.tryLock(LOCK_WAIT_TIME, LOCK_LEASE_TIME, TimeUnit.SECONDS);
            if (!acquired) {
                log.error("获取审核寄养方锁失败，寄养方ID：{}", id);
                return ResponseDTO.fail("审核寄养方失败，系统繁忙，请稍后重试");
            }

            // 1. 查询寄养方信息
            FosterProviderEntity providerEntity = this.getById(id);
            if (providerEntity == null) {
                log.error("审核寄养方失败，寄养方ID不存在或已被删除：{}", id);
                return ResponseDTO.userErrorParam("审核寄养方失败，寄养方不存在或已被删除");
            }

            // 2. 检查当前状态是否允许审核
            if (!Objects.equals(providerEntity.getStatus(), ProviderStatusEnum.PENDING.getValue())) {
                log.error("审核寄养方失败，寄养方当前状态不允许审核，ID：{}，当前状态：{}", id, providerEntity.getStatus());
                return ResponseDTO.userErrorParam("审核寄养方失败，当前状态不允许审核");
            }

            // 3. 验证审核状态值
            if (!Objects.equals(status, ProviderStatusEnum.APPROVED.getValue()) &&
                    !Objects.equals(status, ProviderStatusEnum.REJECTED.getValue())) {
                log.error("审核寄养方失败，审核状态值不合法，ID：{}，状态值：{}", id, status);
                return ResponseDTO.userErrorParam("审核寄养方失败，审核状态值不合法");
            }

            // 4. 更新寄养方状态
            providerEntity.setStatus(status);
            providerEntity.setUpdateTime(LocalDateTime.now());

            boolean result = this.updateById(providerEntity);
            if (!result) {
                log.error("审核寄养方失败，数据库更新失败，ID：{}", id);
                return ResponseDTO.fail("审核寄养方失败，系统繁忙，请稍后重试");
            }

            // 5. 更新缓存
            if (Objects.equals(status, ProviderStatusEnum.APPROVED.getValue())) {
                // 审核通过，更新缓存
                saveProviderToGEO(providerEntity);
            }
            clearProviderCache();

            log.info("审核寄养方成功，ID：{}，状态：{}", id, status);
            return ResponseDTO.okMsg("审核寄养方成功");

        } catch (InterruptedException e) {
            log.error("审核寄养方失败，线程中断异常，ID：{}", id, e);
            Thread.currentThread().interrupt();
            return ResponseDTO.fail("审核寄养方失败，系统繁忙，请稍后重试");
        } catch (Exception e) {
            log.error("审核寄养方失败，ID：{}", id, e);
            return ResponseDTO.fail("审核寄养方失败，系统繁忙，请稍后重试");
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Override
    public ResponseDTO<FosterProviderEntity> getProviderByUserId(Long userId) {
        try {
            // 生成缓存key
            String cacheKey = PROVIDER_USER_CACHE_PREFIX + userId;

            // 使用缓存客户端查询用户寄养方信息
            FosterProviderEntity providerEntity = cacheClient.queryWithPassThrough(cacheKey, userId, FosterProviderEntity.class,
                    this::queryProviderByUserIdFromDb, DETAIL_CACHE_EXPIRE_HOURS, TimeUnit.HOURS);

            if (providerEntity == null) {
                return ResponseDTO.userErrorParam("该用户暂无寄养方信息");
            }

            return ResponseDTO.ok(providerEntity);
        } catch (Exception e) {
            log.error("根据用户ID查询寄养方失败，用户ID：{}", userId, e);
            return ResponseDTO.fail("查询寄养方信息失败，系统繁忙，请稍后重试");
        }
    }

    @Override
    public ResponseDTO<List<ProviderMapVO>> getProviderMapList(ProviderMapQuery query) {
        try {
            // 生成缓存key
            String cacheKey = "foster:provider:map:list:" + generateMapQueryCacheKey(query);

            // 使用缓存客户端查询地图数据
            List<ProviderMapVO> providerList = cacheClient.queryWithLogicalExpire(cacheKey, query, List.class,
                    this::queryProviderMapListFromDb, PAGE_CACHE_EXPIRE_HOURS, TimeUnit.HOURS);

            if (providerList == null || providerList.isEmpty()) {
                return ResponseDTO.ok(List.of());
            }

            return ResponseDTO.ok(providerList);
        } catch (Exception e) {
            log.error("查询寄养方地图列表失败，查询条件：{}", query, e);
            return ResponseDTO.fail("查询寄养方地图列表失败，系统繁忙，请稍后重试");
        }
    }

    @Override
    public ResponseDTO<Map<String, Object>> getProviderMapClusters(ProviderMapQuery query) {
        try {
            // 生成缓存key
            String cacheKey = "foster:provider:map:clusters:" + generateMapQueryCacheKey(query);

            // 使用缓存客户端查询聚类数据
            Map<String, Object> clusters = cacheClient.queryWithLogicalExpire(cacheKey, query, Map.class,
                    this::queryProviderMapClustersFromDb, PAGE_CACHE_EXPIRE_HOURS, TimeUnit.HOURS);

            if (clusters == null || clusters.isEmpty()) {
                return ResponseDTO.ok(Map.of("clusters", List.of(), "total", 0));
            }

            return ResponseDTO.ok(clusters);
        } catch (Exception e) {
            log.error("查询寄养方地图聚类数据失败，查询条件：{}", query, e);
            return ResponseDTO.fail("查询寄养方地图聚类数据失败，系统繁忙，请稍后重试");
        }
    }


    /**
     * 从数据库查询寄养方详情并转换为VO对象
     */
    private ProviderVO queryProviderFromDb(Long id) {
        //log.info("根据寄养方ID查询寄养方详情，寄养方ID：{}", id);
        return  this.getBaseMapper().getVOById( id);
    }

    /**
     * 从数据库查询寄养方分页列表
     */
    private Page<ProviderVO> queryProviderPageFromDb(ProviderQuery query) {
        // 构建查询条件
        LambdaQueryWrapper<FosterProviderEntity> queryWrapper = new LambdaQueryWrapper<>();

        // 基本条件：未删除且已审核通过
        queryWrapper.eq(FosterProviderEntity::getStatus, ProviderStatusEnum.APPROVED.getValue());

        // 条件查询
        if (query.getProviderType() != null) {
            queryWrapper.eq(FosterProviderEntity::getProviderType, query.getProviderType());
        }
        if (query.getCity() != null) {
            queryWrapper.eq(FosterProviderEntity::getCity, query.getCity());
        }
        if (query.getDistrict() != null) {
            queryWrapper.eq(FosterProviderEntity::getDistrict, query.getDistrict());
        }
        if (query.getStatus() != null) {
            queryWrapper.eq(FosterProviderEntity::getStatus, query.getStatus());
        }
        if (query.getMinScore() != null) {
            queryWrapper.ge(FosterProviderEntity::getTotalScore, query.getMinScore());
        }
        if (query.getMaxScore() != null) {
            queryWrapper.le(FosterProviderEntity::getTotalScore, query.getMaxScore());
        }
        if (query.getKeyword() != null && !query.getKeyword().trim().isEmpty()) {
            String keyword = query.getKeyword().trim();
            queryWrapper.and(wrapper -> wrapper
                    .like(FosterProviderEntity::getDescription, keyword));
        }

        // 排序：按创建时间倒序
        queryWrapper.orderByDesc(FosterProviderEntity::getCreateTime);

        // 分页查询
        Page<FosterProviderEntity> entityPage = this.page(new Page<>(query.getPageNum(), query.getPageSize()), queryWrapper);

        // 转换为VO对象
        Page<ProviderVO> voPage = new Page<>();
        BeanUtil.copyProperties(entityPage, voPage);

        // 转换记录列表
        List<ProviderVO> voList = entityPage.getRecords().stream()
                .map(entity -> {
                    ProviderVO vo = new ProviderVO();
                    BeanUtil.copyProperties(entity, vo);
                    return vo;
                })
                .collect(Collectors.toList());

        voPage.setRecords(voList);
        return voPage;
    }

    /**
     * 根据用户ID从数据库查询寄养方信息
     */
    private FosterProviderEntity queryProviderByUserIdFromDb(Long userId) {
        LambdaQueryWrapper<FosterProviderEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FosterProviderEntity::getCreateBy, userId);

        // 获取用户最新的寄养方信息

        return this.getOne(queryWrapper);
    }

    /**
     * 从数据库查询寄养方地图列表
     */
    private List<ProviderMapVO> queryProviderMapListFromDb(ProviderMapQuery query) {
        // 构建查询条件
        LambdaQueryWrapper<FosterProviderEntity> queryWrapper = buildMapQueryWrapper(query);

        // 查询寄养方列表
        List<FosterProviderEntity> providerList = this.list(queryWrapper);
        if (providerList.isEmpty()) {
            return List.of();
        }

        // 转换为地图VO对象
        return providerList.stream()
                .map(entity -> convertToProviderMapVO(query,entity))
                .collect(Collectors.toList());
    }

    @Async
    public void saveProvidersToGEO() {
       List<FosterProviderEntity> providerList = this.list(new LambdaQueryWrapper<FosterProviderEntity>()
                .eq(FosterProviderEntity::getStatus, ProviderStatusEnum.APPROVED.getValue()));
       log.info("saveProvidersToGEO, thread: {}", Thread.currentThread().getName());
       log.info("saveProvidersToGEO, providerList size: {}", providerList.size());
        if (providerList.isEmpty()) {
            return;
        }
        // 存入redis GEO
        providerList.forEach(this::saveProviderToGEO);
    }

    private ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(@NotNull ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

}