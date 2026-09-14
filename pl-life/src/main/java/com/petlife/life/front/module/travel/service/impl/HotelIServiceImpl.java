package com.petlife.life.front.module.travel.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.base.aop.RateLimit;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.base.common.util.CacheClient;
import com.petlife.base.common.util.MapUtil;
import com.petlife.base.common.util.PageUtil;
import com.petlife.base.config.AsyncConfig;
import com.petlife.life.front.module.travel.constants.HotelOrRoomStatus;
import com.petlife.life.front.module.travel.constants.MqConstants;
import com.petlife.life.front.module.travel.constants.ServiceProviderTypeConstants;
import com.petlife.life.front.module.travel.domain.dto.*;
import com.petlife.life.front.module.travel.domain.entity.HotelEntity;
import com.petlife.life.front.module.travel.domain.entity.PetPolicyEntity;
import com.petlife.life.front.module.travel.domain.entity.RoomInventoryEntity;
import com.petlife.life.front.module.travel.domain.entity.RoomTypeEntity;
import com.petlife.life.front.module.travel.domain.query.HotelQuery;
import com.petlife.life.front.module.travel.domain.vo.HotelVO;
import com.petlife.life.front.module.travel.domain.vo.ProductOrderVO;
import com.petlife.life.front.module.travel.mapper.HotelMapper;
import com.petlife.life.front.module.travel.mapper.HotelRoomMapper;
import com.petlife.life.front.module.travel.mapper.RoomTypeMapper;
import com.petlife.life.front.module.travel.service.HotelIService;
import com.petlife.life.front.module.travel.service.PetPolicyIService;
import com.petlife.life.front.module.travel.service.ProductOrderIService;
import com.petlife.life.front.module.travel.service.RoomInventoryIService;
import com.petlife.life.front.module.travel.service.inventory.HotelRoomInventoryRedisService;
import com.petlife.life.front.module.user.domain.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class HotelIServiceImpl extends ServiceImpl<HotelMapper, HotelEntity> implements HotelIService {

    private final AsyncConfig asyncConfig;
    private final RedissonClient redissonClient;
    private final RabbitTemplate rabbitTemplate;
    private final StringRedisTemplate stringRedisTemplate;

    private final HotelRoomMapper hotelRoomMapper;
    private final PetPolicyIService petPolicyService;
    private final RoomInventoryIService roomInventoryService;
    private final ProductOrderIService productOrderIService;
    private final HotelRoomInventoryRedisService hotelRoomInventoryRedisService;



    private final String HOTEL_ROOM_ADD_PREFIX = "hotel_room_add:";
    @Autowired
    private RoomTypeMapper roomTypeMapper;

    @Override
    public ResponseDTO<Boolean> registerHotel(HotelAddForm form)  {
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.fail("用户未登录");
        }
        Long userId = user.getId();
        String lockKey = "hotel:register:" + userId;
        log.info("用户ID: {}, 注册酒店信息: {}", userId, form.toString());
        RLock lock = redissonClient.getLock(lockKey);
        try {
            boolean acquired = lock.tryLock(10, 10, TimeUnit.SECONDS);
            if (!acquired) {
                return ResponseDTO.fail("注册中，请稍后重试");
            }
            HotelEntity hotelEntity = new HotelEntity();
            BeanUtil.copyProperties(form, hotelEntity);
            hotelEntity.setStatus(0);
            hotelEntity.setUserId(userId);

            // 先保存酒店基本信息
            boolean result = this.save(hotelEntity);

            if(!result){
                return ResponseDTO.fail("注册失败");
            }
            // 异步获取并更新经纬度
            CompletableFuture.runAsync(() -> {
                try {
                    if(form.getIsPetFriendly() == 1  && form.getPetPolicy() != null){
                        // 保存宠物政策
                        log.info("保存宠物政策");
                        PetPolicyEntity petPolicyEntity = new PetPolicyEntity();
                        BeanUtil.copyProperties(form.getPetPolicy(), petPolicyEntity);
                        petPolicyEntity.setProviderId(hotelEntity.getId());
                        petPolicyEntity.setTypeId(ServiceProviderTypeConstants.HOTEL);
                        petPolicyService.save(petPolicyEntity);
                    }
                    String address = form.getProvince() + form.getCity() + form.getDistrict() + form.getAddress();
                    log.info("开始获取经纬度，地址: {}", address);
                    BigDecimal[] coordinates = MapUtil.getCoordinatesByAddress(address);
                    if (coordinates.length == 2) {
                        HotelEntity updateEntity = new HotelEntity();
                        updateEntity.setId(hotelEntity.getId());
                        updateEntity.setLatitude(coordinates[0]);
                        updateEntity.setLongitude(coordinates[1]);
                        this.updateById(updateEntity);

                        log.info("酒店经纬度更新成功，酒店ID: {}, 经度: {}, 纬度: {}",
                                hotelEntity.getId(), coordinates[0], coordinates[1]);
                    } else {
                        log.warn("获取到的坐标数据异常，酒店ID: {}", hotelEntity.getId());
                    }
                } catch (Exception e) {
                    log.error("获取坐标失败，酒店ID: {}", hotelEntity.getId(), e);
                }
            }, asyncConfig.getAsyncExecutor());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return ResponseDTO.fail("注册过程中发生错误");
        }finally {
            lock.unlock();
        }
        return ResponseDTO.success(true);
    }

    @Override
    public ResponseDTO<Boolean> deleteHotel(Long hotelId, Long userId) {
        CompletableFuture<Integer> deleteHotelRoomsTask = CompletableFuture.supplyAsync(() -> {
            // 删除酒店下的所有房间
            return roomTypeMapper.delete(new LambdaQueryWrapper<RoomTypeEntity>()
                    .eq(RoomTypeEntity::getHotelId, hotelId));
        }, asyncConfig.getAsyncExecutor());
        CompletableFuture<Boolean> updateHotelStatusTask = CompletableFuture.supplyAsync(() -> {
            // 更新酒店状态为删除
            return this.update(new UpdateWrapper<HotelEntity>().set("status", HotelOrRoomStatus.DELETE).eq("id", hotelId));
        }, asyncConfig.getAsyncExecutor());
        CompletableFuture.allOf(deleteHotelRoomsTask, updateHotelStatusTask).join();
        Integer res1 = deleteHotelRoomsTask.join();
        Boolean res2 = updateHotelStatusTask.join();
        if(res1 == 0 || !res2){
            return ResponseDTO.fail("删除酒店失败");
        }
        return ResponseDTO.success(true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<Boolean> updateHotel(HotelUpdateForm updateForm) {
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.fail("用户未登录");
        }
        Long userId = user.getId();

        String lockKey = "hotel:update:" + updateForm.getId();
        RLock lock = redissonClient.getLock(lockKey);

        try {
            boolean acquired = lock.tryLock(10, 10, TimeUnit.SECONDS);
            HotelEntity old = this.getById(updateForm.getId());
            if (!acquired) {
                return ResponseDTO.fail("更新中，请稍后重试");
            }
            if(old == null){
                return ResponseDTO.fail("酒店不存在");
            }
            if(!old.getUserId().equals(userId)){
                return ResponseDTO.fail("您没有权限更新该酒店");
            }
            String oldAddress = old.getProvince() + old.getCity() + old.getDistrict() + old.getAddress();
            String newAddress = updateForm.getProvince() + updateForm.getCity() + updateForm.getDistrict() + updateForm.getAddress();
            if(!oldAddress.equals(newAddress)){
                //更新经纬度
                try {
                    BigDecimal[] coordinates = MapUtil.getCoordinatesByAddress(newAddress);
                    if (coordinates.length == 2) {
                        HotelEntity updateEntity = new HotelEntity();
                        updateEntity.setLatitude(coordinates[0]);
                        updateEntity.setLongitude(coordinates[1]);
                        log.info("酒店经纬度更新成功，酒店ID: {}, 经度: {}, 纬度: {}",
                                old.getId(), coordinates[0], coordinates[1]);
                    } else {
                        log.warn("获取到的坐标数据异常，酒店ID: {}", old.getId());
                    }
                } catch (Exception e) {
                    log.error("获取坐标失败，酒店ID: {}", old.getId(), e);
                }
            }
            // 删除旧的宠物政策
            if(old.getIsPetFriendly() == 1 && updateForm.getIsPetFriendly() != null && updateForm.getIsPetFriendly() == 1){{
                  CompletableFuture.runAsync(() -> {
                    petPolicyService.remove(new LambdaQueryWrapper<PetPolicyEntity>().eq(PetPolicyEntity::getProviderId, old.getId()).eq(PetPolicyEntity::getTypeId, ServiceProviderTypeConstants.HOTEL));
                  });
            }}
            BeanUtil.copyProperties(updateForm, old);
            old.setUpdateTime(LocalDateTime.now());

            boolean result = this.updateById(old);
            if(!result){
                return ResponseDTO.fail("更新失败");
            }
        }catch (Exception e){
            log.error("更新酒店失败，酒店ID: {}", updateForm.getId(), e);
            return ResponseDTO.fail("更新失败");
        }finally {
            lock.unlock();
        }
        return ResponseDTO.success(true);
    }

    @Override
    public ResponseDTO<Boolean> addRoomType(RoomTypeDTO form) {
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.fail("用户未登录");
        }
        Long userId = user.getId();
        RLock lock = redissonClient.getLock(HOTEL_ROOM_ADD_PREFIX + form.getRoomName());
        try{
            boolean acquired = lock.tryLock(10, 10, TimeUnit.SECONDS);
            if (!acquired) {
                return ResponseDTO.fail("添加房间类型中，请稍后重试");
            }
            HotelEntity hotelEntity = this.getById(form.getHotelId());
            if(hotelEntity == null){
                return ResponseDTO.fail("酒店不存在");
            }
            if(!hotelEntity.getUserId().equals(userId)){
                return ResponseDTO.fail("您没有权限添加房间类型到该酒店");
            }
            RoomTypeEntity room = new RoomTypeEntity();
            room.setHotelId(form.getHotelId())
                    .setPicture(form.getPicture())
                    .setCreateTime(LocalDateTime.now())
                    .setBedType(form.getBedType())
                    .setRoomName(form.getRoomName())
                    .setBasePrice(form.getBasePrice())
                    .setDescription(form.getDescription())
                    .setMaxPeople(form.getMaxPeople())
                    .setStatus(HotelOrRoomStatus.NORMAL)
                    .setUpdateTime(LocalDateTime.now());
            int insert = hotelRoomMapper.insert(room);
            if(insert <= 0){
                return ResponseDTO.fail("添加房间类型失败");
            }
            //TODO: 通知用户房间类型添加成功
            notifyUser();
            return ResponseDTO.success(true);
        }catch (Exception e){
            log.error("添加房间类型过程中发生错误", e);
            return ResponseDTO.fail("添加房间类型过程中发生错误");
        }finally {
            lock.unlock();
        }
    }

    public ResponseDTO<Boolean> updateRoomType(RoomTypeUpdateDTO dto) {
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.fail("用户未登录");
        }
        Long userId = user.getId();
        RLock lock = redissonClient.getLock(HOTEL_ROOM_ADD_PREFIX + dto.getRoomName());
        try{
            boolean acquired = lock.tryLock(10, 10, TimeUnit.SECONDS);
            if (!acquired) {
                return ResponseDTO.fail("更新房间类型中，请稍后重试");
            }
            RoomTypeEntity exist = roomTypeMapper.selectOne(
                    new LambdaQueryWrapper<RoomTypeEntity>().eq(RoomTypeEntity::getId, dto.getId()).eq(RoomTypeEntity::getHotelId, dto.getHotelId()));
            if(exist == null){
                return ResponseDTO.fail("房型不存在");
            }
            BeanUtil.copyProperties(dto, exist);
            exist.setUpdateTime(LocalDateTime.now());
            int res = roomTypeMapper.updateById(exist);
            if(res <= 0){
                return ResponseDTO.fail("更新失败");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }finally {
            lock.unlock();
        }
        return ResponseDTO.success(true);

    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    @RateLimit(dimensions = RateLimit.Dimension.GLOBAL,count = 30)
    public ResponseDTO<ProductOrderVO> bookRoom(ProductOrderDTO orderDTO) {
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.fail("用户未登录");
        }
        Long userId = user.getId();

        if (orderDTO.getHotelId() == null || orderDTO.getProductId() == null
                || orderDTO.getProductCount() == null || orderDTO.getCheckInDate() == null
                || orderDTO.getCheckOutDate() == null) {
            return ResponseDTO.fail("预订参数不完整");
        }

        RoomTypeEntity roomType = hotelRoomMapper.selectOne(
                new LambdaQueryWrapper<RoomTypeEntity>().eq(RoomTypeEntity::getId, orderDTO.getProductId()));
        if (roomType == null) {
            return ResponseDTO.fail("房型不存在");
        }

        boolean inventoryHeldInRedis = false;
        try {
            roomInventoryService.deductInventoryForStay(
                    orderDTO.getHotelId(),
                    orderDTO.getProductId(),
                    orderDTO.getCheckInDate(),
                    orderDTO.getCheckOutDate(),
                    orderDTO.getProductCount());
            inventoryHeldInRedis = true;
            ProductOrderVO vo = productOrderIService.saveHotelBookingOrder(orderDTO, userId);
            inventoryHeldInRedis = false;
            // 发送延迟消息通知用户
            Map<String, Object> map = new HashMap<>();
            map.put("orderNo", vo.getOrderNo());
            rabbitTemplate.convertAndSend(MqConstants.DELAY_EXCHANGE_NAME, MqConstants.DELAY_ORDER_KEY, map, new MessagePostProcessor() {
                @Override
                public Message postProcessMessage(Message message) throws AmqpException {
                    message.getMessageProperties().setExpiration("15*60*1000");
                    return message;
                }
            });
            return ResponseDTO.success(vo);
        } catch (RuntimeException e) {
            if (inventoryHeldInRedis) {
                hotelRoomInventoryRedisService.rollbackStay(
                        orderDTO.getHotelId(),
                        orderDTO.getProductId(),
                        orderDTO.getCheckInDate(),
                        orderDTO.getCheckOutDate(),
                        orderDTO.getProductCount());
            }
            throw e;
        }
    }

    public void notifyUser(){
        // 通知用户订单创建成功
        // 这里可以调用短信、邮件等通知服务
        // 例如：sendSmsNotification(productOrderEntity);
        // sendEmailNotification(productOrderEntity);

    }

    private void buildRedisCacheForInventory(Long hotelId, Long roomTypeId, LocalDate checkIn, LocalDate checkOut) {
        List<RoomInventoryEntity> rows = roomInventoryService.getBaseMapper().selectList(
                new LambdaQueryWrapper<RoomInventoryEntity>()
                        .eq(RoomInventoryEntity::getHotelId, hotelId)
                        .eq(RoomInventoryEntity::getRoomTypeId, roomTypeId)
                        .ge(RoomInventoryEntity::getSaleDate, checkIn)
                        .lt(RoomInventoryEntity::getSaleDate, checkOut)
        );
        for (RoomInventoryEntity row : rows) {
            stringRedisTemplate.opsForHash().putIfAbsent(buildKey(row.getHotelId(), row.getRoomTypeId()), row.getSaleDate().toString(), row.getAvailableCount());
        }
    }
    private static  String buildKey(long hotelId, long roomTypeId) {
        return "hotel:inv:avail:" + hotelId + ":" + roomTypeId;
    }



    // ================ Redis缓存查询方法实现 ================

    @Autowired
    private HotelCacheService hotelCacheService;

    @Autowired
    private CacheClient cacheClient;

    @Override
    public ResponseDTO<PageResult<HotelVO>> searchHotelsWithCache(HotelQuery query) {
        String errorMsg = checkPageParams(query);
        if (errorMsg != null) {
            return ResponseDTO.fail(errorMsg);
        }
        String key = buildHotelListPageCacheKey(query);
        PageResult<HotelVO> cachedList = cacheClient.queryWithPassThrough(key,0,PageResult.class,(id) -> searchHotelsFromDB(query),2L, TimeUnit.HOURS);
        if (cachedList != null) {
            log.debug("从缓存获取酒店列表成功，查询条件: {}", query);
            return ResponseDTO.success(cachedList);
        }

        return ResponseDTO.success(null);
    }




    @Override
    public ResponseDTO<HotelVO> getHotelByIdWithCache(Long id) {
        try {
            if (id == null || id <= 0) {
                return ResponseDTO.fail("酒店ID不能为空");
            }

            // 1. 尝试从缓存获取
            HotelVO cachedHotel = hotelCacheService.getHotelByIdFromCache(id);
            if (cachedHotel != null) {
                log.debug("从缓存获取酒店详情成功，酒店ID: {}", id);
                return ResponseDTO.success(cachedHotel);
            }

            // 2. 缓存未命中，查询数据库
            log.debug("缓存未命中，查询数据库获取酒店详情，酒店ID: {}", id);
            HotelEntity hotelEntity = this.getById(id);
            if (hotelEntity == null) {
                return ResponseDTO.fail("酒店不存在");
            }

            // 转换为VO
            HotelVO hotelVO = convertToVO(hotelEntity);

            // 3. 缓存查询结果
            hotelCacheService.cacheHotel(hotelVO);

            return ResponseDTO.success(hotelVO);

        } catch (Exception e) {
            log.error("获取酒店详情失败，酒店ID: {}", id, e);
            return ResponseDTO.fail("获取失败: " + e.getMessage());
        }
    }


    @Override
    public ResponseDTO<Object> getHotelCacheStats() {
        try {
            HotelCacheService.CacheStats stats = hotelCacheService.getCacheStats();
            return ResponseDTO.success(stats);
        } catch (Exception e) {
            log.error("获取酒店缓存统计失败", e);
            return ResponseDTO.fail("获取统计失败: " + e.getMessage());
        }
    }

    // ================ 私有方法 ================

    /**
     * 从数据库查询酒店列表
     */

    /**
     * 构建查询条件
     */


    /**
     * 实体转换为VO（用于分页查询）
     */
    private HotelVO convertToPageVO(HotelEntity entity, HotelQuery query) {
        HotelVO vo = convertToVO(entity);
        
        // 计算距离（如果提供了当前位置）
        if (query != null && query.getCurrentLongitude() != null && query.getCurrentLatitude() != null
            && vo.getLatitude() != null && vo.getLongitude() != null) {
            
            double distance = com.petlife.base.util.DistanceUtil.calculateDistance(
                query.getCurrentLatitude().doubleValue(),
                query.getCurrentLongitude().doubleValue(),
                vo.getLatitude().doubleValue(),
                vo.getLongitude().doubleValue()
            );
            
            vo.setDistance(distance);
        }
        
        return vo;
    }

    /**
     * 实体转换为VO（基础方法）
     */
    private HotelVO convertToVO(HotelEntity entity) {
        if (entity == null) {
            return null;
        }
        
        HotelVO vo = new HotelVO();
        vo.setId(entity.getId());
        vo.setUserId(entity.getUserId());
        vo.setPetPolicyId(entity.getPetPolicyId());
        vo.setName(entity.getName());
        vo.setPicture(entity.getPicture());
        vo.setIsPetFriendly(entity.getIsPetFriendly());
        vo.setProvince(entity.getProvince());
        vo.setCity(entity.getCity());
        vo.setDistrict(entity.getDistrict());
        vo.setAddress(entity.getAddress());
        vo.setLatitude(entity.getLatitude());
        vo.setLongitude(entity.getLongitude());
        vo.setStarLevel(entity.getStarLevel());
        vo.setPhone(entity.getPhone());
        vo.setRating(entity.getRating());
        vo.setCreateTime(entity.getCreateTime());
        vo.setUpdateTime(entity.getUpdateTime());
        
        // 这里可以添加关联数据的查询，如宠物政策、房间类型等
        
        return vo;
    }

    private PageResult<HotelVO> searchHotelsFromDB(HotelQuery query) {
        // 构建查询条件
        LambdaQueryWrapper<HotelEntity> wrapper = buildQueryWrapper(query);

        // 分页查询
        Page<HotelEntity> page = this.page(
                new Page<>(query.getPageNum(), query.getPageSize()),
                wrapper
        );
        // 转换为VO并计算距离（如果需要）
        List<HotelVO> hotelList = page.getRecords().stream()
                .map(entity -> convertToPageVO(entity, query))
                .collect(Collectors.toList());

        return PageUtil.convert2PageResult(page, hotelList);
    }
    private String  checkPageParams(HotelQuery query) {
        if (query == null) {
            return "参数不能为空";
        }

        if (query.getPageNum() == null || query.getPageNum() < 1) {
            return "页码不能小于1";
        }

        if (query.getPageSize() == null || query.getPageSize() < 1) {
            return "每页数量不能小于1";
        }

        return null;
    }

    /**
     * 构建酒店列表缓存键
     */
    private String buildHotelListPageCacheKey(HotelQuery query) {
        StringBuilder keyBuilder = new StringBuilder("hotel:list:");

        // 添加查询条件到缓存键
        if (query.getName() != null) {
            keyBuilder.append("name:").append(query.getName().hashCode()).append(":");
        }
        if (query.getIsPetFriendly() != null) {
            keyBuilder.append("pet:").append(query.getIsPetFriendly()).append(":");
        }
        if (query.getProvince() != null) {
            keyBuilder.append("province:").append(query.getProvince().hashCode()).append(":");
        }
        if (query.getCity() != null) {
            keyBuilder.append("city:").append(query.getCity().hashCode()).append(":");
        }
        if (query.getDistrict() != null) {
            keyBuilder.append("district:").append(query.getDistrict().hashCode()).append(":");
        }
        if (query.getMinStarLevel() != null) {
            keyBuilder.append("minStar:").append(query.getMinStarLevel()).append(":");
        }
        if (query.getMaxStarLevel() != null) {
            keyBuilder.append("maxStar:").append(query.getMaxStarLevel()).append(":");
        }
        if (query.getMinRating() != null) {
            keyBuilder.append("minRating:").append(query.getMinRating()).append(":");
        }
        if (query.getMaxRating() != null) {
            keyBuilder.append("maxRating:").append(query.getMaxRating()).append(":");
        }

        // 添加分页信息
        keyBuilder.append("page:").append(query.getPageNum()).append(":");
        keyBuilder.append("size:").append(query.getPageSize());

        return keyBuilder.toString();
    }

    private LambdaQueryWrapper<HotelEntity> buildQueryWrapper(HotelQuery query) {
        LambdaQueryWrapper<HotelEntity> wrapper = new LambdaQueryWrapper<>();

        // 状态过滤（只查询正常状态的酒店）
        wrapper.eq(HotelEntity::getStatus, 1);

        if (query != null) {
            // 名称模糊查询
            if (query.getName() != null && !query.getName().trim().isEmpty()) {
                wrapper.like(HotelEntity::getName, query.getName().trim());
            }

            // 是否允许带宠物
            if (query.getIsPetFriendly() != null) {
                wrapper.eq(HotelEntity::getIsPetFriendly, query.getIsPetFriendly());
            }

            // 地区查询
            if (query.getProvince() != null && !query.getProvince().trim().isEmpty()) {
                wrapper.eq(HotelEntity::getProvince, query.getProvince().trim());
            }

            if (query.getCity() != null && !query.getCity().trim().isEmpty()) {
                wrapper.eq(HotelEntity::getCity, query.getCity().trim());
            }

            if (query.getDistrict() != null && !query.getDistrict().trim().isEmpty()) {
                wrapper.eq(HotelEntity::getDistrict, query.getDistrict().trim());
            }

            // 星级范围查询
            if (query.getMinStarLevel() != null) {
                wrapper.ge(HotelEntity::getStarLevel, query.getMinStarLevel());
            }

            if (query.getMaxStarLevel() != null) {
                wrapper.le(HotelEntity::getStarLevel, query.getMaxStarLevel());
            }

            // 评分范围查询
            if (query.getMinRating() != null) {
                wrapper.ge(HotelEntity::getRating, query.getMinRating());
            }

            if (query.getMaxRating() != null) {
                wrapper.le(HotelEntity::getRating, query.getMaxRating());
            }

            // 距离范围筛选（如果有最大距离限制）
            if (query.getCurrentLongitude() != null && query.getCurrentLatitude() != null
                    && query.getMaxDistance() != null) {
                // 使用边界框优化查询（近似距离筛选）
                double[] bbox = com.petlife.base.util.DistanceUtil.calculateBoundingBox(
                        query.getCurrentLatitude().doubleValue(),
                        query.getCurrentLongitude().doubleValue(),
                        query.getMaxDistance()
                );

                wrapper.between(HotelEntity::getLatitude,
                        BigDecimal.valueOf(bbox[0]), BigDecimal.valueOf(bbox[1]));
                wrapper.between(HotelEntity::getLongitude,
                        BigDecimal.valueOf(bbox[2]), BigDecimal.valueOf(bbox[3]));
            }

            // 地理位置排序（如果有经纬度）
            if (query.getCurrentLongitude() != null && query.getCurrentLatitude() != null) {
                // 按经纬度近似排序（后续在内存中精确排序）
                wrapper.orderByAsc(HotelEntity::getLatitude, HotelEntity::getLongitude);
            } else {
                // 默认按创建时间倒序
                wrapper.orderByDesc(HotelEntity::getCreateTime);
            }
        } else {
            // 默认排序
            wrapper.orderByDesc(HotelEntity::getCreateTime);
        }

        return wrapper;
    }
}