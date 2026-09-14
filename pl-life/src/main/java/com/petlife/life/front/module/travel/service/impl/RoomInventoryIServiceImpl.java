package com.petlife.life.front.module.travel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.base.handler.BusinessException;
import com.petlife.life.front.module.travel.domain.dto.RoomInventoryAddBatchForm;
import com.petlife.life.front.module.travel.domain.dto.RoomInventoryAddForm;
import com.petlife.life.front.module.travel.domain.entity.RoomInventoryEntity;
import com.petlife.life.front.module.travel.domain.entity.RoomTypeEntity;
import com.petlife.life.front.module.travel.mapper.RoomInventoryEntityMapper;
import com.petlife.life.front.module.travel.mapper.RoomTypeMapper;
import com.petlife.life.front.module.travel.service.RoomInventoryIService;
import com.petlife.life.front.module.travel.service.inventory.HotelRoomInventoryRedisService;
import com.petlife.life.front.module.user.domain.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
public class RoomInventoryIServiceImpl extends ServiceImpl<RoomInventoryEntityMapper, RoomInventoryEntity> implements RoomInventoryIService {

    @Autowired
    private RoomInventoryEntityMapper roomInventoryEntityMapper;
    @Autowired
    private RoomTypeMapper roomTypeMapper;
    @Autowired
    private HotelRoomInventoryRedisService hotelRoomInventoryRedisService;
    @Autowired
    @Lazy // 避免循环依赖
    private RoomInventoryIService self; // 注入自身代理
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    ThreadPoolExecutor priceCalendarThreadPool = new ThreadPoolExecutor(16, 20, 60, TimeUnit.SECONDS, new ArrayBlockingQueue<>(2000));

    /**
     * 初始化房间库存,价格以房间基础价格为准
     * @param dto 房间库存DTO对象
     * @return 响应DTO
     */
    public ResponseDTO<Boolean> addRoomInventory(RoomInventoryAddForm dto){
        UserVO user = UserHolder.getUser();
        if(user == null){
            return ResponseDTO.fail("用户不存在");
        }
        List<RoomInventoryEntity> addList = new ArrayList<>();
        //1.获取房间类型
        RoomTypeEntity roomTypeEntity = roomTypeMapper.selectById(dto.getRoomTypeId());
        if(roomTypeEntity == null) {
            return ResponseDTO.fail("房间类型不存在");
        }
        //2.获取房间库存
        List<RoomInventoryEntity> exists = roomInventoryEntityMapper.selectList(new LambdaQueryWrapper<RoomInventoryEntity>().eq(RoomInventoryEntity::getHotelId, dto.getHotelId())
                .eq(RoomInventoryEntity::getRoomTypeId, dto.getRoomTypeId()));
        List<LocalDate> saleDates = exists.stream().map(RoomInventoryEntity::getSaleDate).collect(Collectors.toList());

        //3.校验数据合法性
        RoomInventoryEntity roomInventoryEntity = new RoomInventoryEntity();
        roomInventoryEntity.setHotelId(dto.getHotelId());
        roomInventoryEntity.setRoomTypeId(dto.getRoomTypeId());
        List<RoomInventoryAddForm.priceDate> priceDates = dto.getPriceDates();
        for (RoomInventoryAddForm.priceDate priceDate : priceDates) {
                if (saleDates.contains(priceDate.getSaleDate())) {
                    return ResponseDTO.fail(priceDate.getSaleDate() + "房间库存已存在");
                }
                if (priceDate.getStatus() == null) {
                    return ResponseDTO.fail(priceDate.getSaleDate() + "房间库存状态为空");
                }
                roomInventoryEntity.setSaleDate(priceDate.getSaleDate());
                roomInventoryEntity.setPrice(priceDate.getPrice());
                roomInventoryEntity.setTotalCount(priceDate.getTotalCount());
                roomInventoryEntity.setLockedCount(0);
                roomInventoryEntity.setAvailableCount(priceDate.getTotalCount());
                roomInventoryEntity.setStatus(priceDate.getStatus());
                addList.add(roomInventoryEntity);
        }
        if(!self.saveBatch(addList)){
            return ResponseDTO.fail("房间库存添加失败");
        }
        hotelRoomInventoryRedisService.syncRangeFromEntities(addList);
        return ResponseDTO.success(true);
    }

    @Override
    public ResponseDTO<Boolean> addBatchRoomInventory(RoomInventoryAddBatchForm dto) {
        //1.异步获取数据： 房间类型、房间库存
        CompletableFuture<RoomTypeEntity> roomTypeFuture = CompletableFuture.supplyAsync(() -> {
            return roomTypeMapper.selectOne(new LambdaQueryWrapper<RoomTypeEntity>().eq(RoomTypeEntity::getId, dto.getRoomTypeId()).eq(RoomTypeEntity::getStatus, 1));
        }, priceCalendarThreadPool);
        CompletableFuture<List<RoomInventoryEntity>> roomInventoryFuture = CompletableFuture.supplyAsync(() -> {
            return this.getBaseMapper().selectList(new LambdaQueryWrapper<RoomInventoryEntity>()
                    .eq(RoomInventoryEntity::getHotelId, dto.getHotelId())
                    .eq(RoomInventoryEntity::getRoomTypeId, dto.getRoomTypeId())
                    .between(RoomInventoryEntity::getSaleDate, dto.getStartTime(), dto.getEndTime())
            );

        }, priceCalendarThreadPool);
        CompletableFuture.allOf(roomTypeFuture, roomInventoryFuture).join();
        RoomTypeEntity roomType = roomTypeFuture.join();
        List<RoomInventoryEntity> entities = roomInventoryFuture.join();
        if(!entities.isEmpty()){
            return ResponseDTO.fail("时间段内的房间库存部分或者全部存在");
        }
        if(roomType == null){
            return ResponseDTO.fail("房间类型错了");
        }

        long daysBetween = ChronoUnit.DAYS.between(dto.getStartTime(), dto.getEndTime()) + 1;
        List<RoomInventoryEntity> addList = IntStream.range(0, (int) daysBetween).mapToObj(i -> {
            RoomInventoryEntity roomInventoryEntity = new RoomInventoryEntity();
            roomInventoryEntity.setHotelId(dto.getHotelId());
            roomInventoryEntity.setRoomTypeId(dto.getRoomTypeId());
            roomInventoryEntity.setSaleDate(dto.getStartTime().plusDays(i));
            roomInventoryEntity.setPrice(dto.getPrice());
            roomInventoryEntity.setTotalCount(dto.getTotalCount());
            roomInventoryEntity.setAvailableCount(dto.getTotalCount());
            roomInventoryEntity.setStatus(dto.getStatus());
            return roomInventoryEntity;
        }).collect(Collectors.toList());
        if(!self.saveBatch(addList)){
            return ResponseDTO.fail("房间库存添加失败");
        }
        hotelRoomInventoryRedisService.syncRangeFromEntities(addList);
        return ResponseDTO.success(true);
    }

//    public ResponseDTO<Boolean> initRoomInventoryBatch(RoomInventoryAddBatchForm dto){
//        UserVO user = UserHolder.getUser();
//        if(user == null){
//            return ResponseDTO.fail("用户不存在");
//        }
//        // 1.校验数据合法性
//        RoomTypeEntity roomTypeEntity = roomTypeMapper.selectOne(new LambdaQueryWrapper<RoomTypeEntity>().eq(RoomTypeEntity::getId, dto.getRoomTypeId()));
//        if(roomTypeEntity == null) {
//            return ResponseDTO.fail("房间类型不存在");
//        }
//        if(dto.getStartTime().isAfter(dto.getEndTime())){
//            return ResponseDTO.fail("起始时间不能晚于结束时间");
//        }
//        if (dto.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
//            return ResponseDTO.fail("Bro,Are you crazy?");
//        }
//        // 2. 批量生成房间库存实体
//       BigDecimal basePrice = dto.getPrice();
//        // 计算日期范围
//        long days = java.time.temporal.ChronoUnit.DAYS.between(dto.getStartTime(), dto.getEndTime()) + 1;
//        List<RoomInventoryEntity> entities = IntStream.range(0, (int)days)
//                .mapToObj(i -> {
//                    RoomInventoryEntity entity = new RoomInventoryEntity();
//                    entity.setHotelId(dto.getHotelId());
//                    entity.setRoomTypeId(dto.getRoomTypeId());
//                    entity.setSaleDate(dto.getStartTime().plusDays(i));
//                    entity.setPrice(basePrice);
//                    entity.setTotalCount(dto.getTotalCount());
//                    return entity;
//                })
//                .collect(Collectors.toList());
//        // 使用MyBatis Plus的批量插入
//        boolean res = self.saveBatch(entities, entities.size());
//        if(!res){
//            return ResponseDTO.fail("批量添加房间库存失败");
//        }
//        for (RoomInventoryEntity e : entities) {
//            if (e.getAvailableCount() == null && e.getTotalCount() != null) {
//                e.setAvailableCount(e.getTotalCount());
//            }
//        }
//        hotelRoomInventoryRedisService.syncRangeFromEntities(entities);
//        return ResponseDTO.success(true);
//    }

    @Override
    public ResponseDTO<Boolean> updateRoomInventory(RoomInventoryAddForm form) {
        UserVO user = UserHolder.getUser();
        if (user == null) {
            return ResponseDTO.fail("用户不存在");
        }

        for (RoomInventoryAddForm.priceDate pd : form.getPriceDates()) {
            RoomInventoryEntity existing = roomInventoryEntityMapper.selectOne(new LambdaQueryWrapper<RoomInventoryEntity>()
                    .eq(RoomInventoryEntity::getHotelId, form.getHotelId())
                    .eq(RoomInventoryEntity::getRoomTypeId, form.getRoomTypeId())
                    .eq(RoomInventoryEntity::getSaleDate, pd.getSaleDate()));
            if (existing == null) {
                return ResponseDTO.fail(pd.getSaleDate() + " 无库存记录，请先初始化日历");
            }
            if (pd.getTotalCount() != null && pd.getTotalCount() < 0) {
                return ResponseDTO.fail(pd.getSaleDate() + " 总库存不能为负");
            }
            int oldTotal = existing.getTotalCount() == null ? 0 : existing.getTotalCount();
            int oldAvail = existing.getAvailableCount() == null ? 0 : existing.getAvailableCount();
            int allocated = oldTotal - oldAvail;
            RoomInventoryEntity patch = new RoomInventoryEntity();
            patch.setId(existing.getId());
            if (pd.getPrice() != null) {
                patch.setPrice(pd.getPrice());
            }
            if (pd.getStatus() != null) {
                patch.setStatus(pd.getStatus());
            }
            if (pd.getTotalCount() != null) {
                int newAvail = pd.getTotalCount() - allocated;
                if (newAvail < 0) {
                    return ResponseDTO.fail(pd.getSaleDate() + " 总库存不能低于已售出/已占用量");
                }
                patch.setTotalCount(pd.getTotalCount());
                patch.setAvailableCount(newAvail);
            }
            if (patch.getPrice() == null && patch.getStatus() == null && patch.getTotalCount() == null) {
                continue;
            }
            if (roomInventoryEntityMapper.updateById(patch) <= 0) {
                return ResponseDTO.fail(pd.getSaleDate() + " 更新失败");
            }
            RoomInventoryEntity refreshed = roomInventoryEntityMapper.selectById(existing.getId());
            if (refreshed != null) {
                hotelRoomInventoryRedisService.syncRangeFromEntities(List.of(refreshed));
            }
        }
        return ResponseDTO.success(true);
    }
    /**
     * 热身库存缓存
     * @param hotelId 酒店ID
     * @param roomTypeId 房型ID
     * @param startInclusive 开始日期（包含）
     * @param endInclusive 结束日期（包含）
     */
    @Override
    public void warmInventoryCache(Long hotelId, Long roomTypeId, LocalDate startInclusive, LocalDate endInclusive) {
        if (hotelId == null || roomTypeId == null || startInclusive == null || endInclusive == null
                || endInclusive.isBefore(startInclusive)) {
            return;
        }
        List<RoomInventoryEntity> rows = roomInventoryEntityMapper.selectByDateRange(hotelId, roomTypeId, startInclusive, endInclusive);
        hotelRoomInventoryRedisService.syncRangeFromEntities(rows);
    }
    /**
     * 扣减房间库存
     * @param hotelId 酒店ID
     * @param roomTypeId 房型ID
     * @param checkIn 入住日期
     * @param checkOutExclusive 离店日期（不包含）
     * @param roomQty 预订间数
     */
    @Override
    public void deductInventoryForStay(Long hotelId, Long roomTypeId, LocalDate checkIn, LocalDate checkOutExclusive, int roomQty) { 
        if (hotelId == null || roomTypeId == null) { 
            throw new BusinessException("酒店或房型不能为空"); 
        } 
        if (roomQty <= 0) { 
            throw new BusinessException("预订间数无效"); 
        } 
        if (checkIn == null || checkOutExclusive == null || !checkOutExclusive.isAfter(checkIn)) { 
            throw new BusinessException("入住/离店日期无效，离店日须晚于入住日"); 
        } 
        long nights = ChronoUnit.DAYS.between(checkIn, checkOutExclusive); 
        if (nights <= 0) { 
            throw new BusinessException("至少预订一晚"); 
        } 
        
        // 生成订单ID（用于防止重复操作）
        String orderId = generateOrderId();
        
        // 构建Redis键列表
        List<String> redisKeys = new ArrayList<>((int) nights); 
        for (LocalDate d = checkIn; d.isBefore(checkOutExclusive); d = d.plusDays(1)) { 
            redisKeys.add(hotelRoomInventoryRedisService.buildKey(hotelId, roomTypeId, d)); 
        } 
        
        // 最大重试次数
        final int maxAttempts = 3; 
        
        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            try {
                // 1. 使用Lua脚本进行原子库存扣减
                Map<String, Object> result = executeDeductInventoryScript(redisKeys, roomQty, orderId);
                
                if (Boolean.TRUE.equals(result.get("success"))) {
                    // 库存扣减成功，同步到数据库
                    persistDeductToDatabase(hotelId, roomTypeId, checkIn, checkOutExclusive, roomQty);
                    return;
                } else {
                    // 检查是否需要重建库存
                    if (needRebuildInventory(result)) {
                        // 重建库存并重试
                        rebuildMissingInventory(hotelId, roomTypeId, checkIn, checkOutExclusive);
                        continue;
                    } else {
                        // 库存不足，直接返回错误
                        throw new BusinessException(getErrorMessage(result));
                    }
                }
                
            } catch (BusinessException e) {
                // 业务异常直接抛出
                throw e;
            } catch (Exception e) {
               // log.warn("库存扣减尝试 {} 失败，准备重试", attempt + 1, e);
                
                if (attempt == maxAttempts - 1) {
                    throw new BusinessException("预订繁忙，请重试");
                }
                
                // 短暂等待后重试
                try {
                    Thread.sleep(100 * (attempt + 1));
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new BusinessException("操作被中断");
                }
            }
        }
        
        throw new BusinessException("预订繁忙，请重试"); 
    }

    /**
     * 生成订单ID（用于防止重复操作）
     */
    private String generateOrderId() {
        return "ORDER_" + System.currentTimeMillis() + "_" + ThreadLocalRandom.current().nextInt(1000, 9999);
    }

    /**
     * 执行库存扣减Lua脚本
     */
    private Map<String, Object> executeDeductInventoryScript(List<String> redisKeys, int roomQty, String orderId) {
        try {
            // 读取Lua脚本
            String luaScript = readLuaScript("deduct_inventory_stay.lua");
            
            // 准备参数
            List<String> keys = redisKeys;
            List<String> args = Arrays.asList(
                String.valueOf(roomQty),
                orderId,
                "300"  // 锁定过期时间5分钟
            );
            
            // 执行脚本
            Object result = redisTemplate.execute(
                new RedisScript<Object>() {
                    @Override
                    public String getSha1() {
                        return null; // 让RedisTemplate自动计算SHA1
                    }

                    @Override
                    public Class<Object> getResultType() {
                        return Object.class;
                    }

                    @Override
                    public String getScriptAsString() {
                        return luaScript;
                    }
                },
                keys,
                args.toArray()
            );
            
            return parseLuaResult(result);
            
        } catch (Exception e) {
            log.error("执行库存扣减Lua脚本失败", e);
            throw new BusinessException("库存操作失败，请重试");
        }
    }

    /**
     * 读取Lua脚本文件
     */
    private String readLuaScript(String fileName) {
        try {
            Resource resource = new ClassPathResource(fileName);
            return new String(Files.readAllBytes(resource.getFile().toPath()), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new BusinessException("系统配置错误");
        }
    }

    /**
     * 解析Lua脚本返回结果
     */
    private Map<String, Object> parseLuaResult(Object result) {
        Map<String, Object> resultMap = new HashMap<>();
        
        if (result instanceof List) {
            List<?> listResult = (List<?>) result;
            for (int i = 0; i < listResult.size(); i += 2) {
                if (i + 1 < listResult.size()) {
                    resultMap.put(String.valueOf(listResult.get(i)), listResult.get(i + 1));
                }
            }
        } else if (result instanceof Map) {
            resultMap.putAll((Map<? extends String, ?>) result);
        } else {
            resultMap.put("raw", result);
        }
        
        return resultMap;
    }

    /**
     * 检查是否需要重建库存
     */
    private boolean needRebuildInventory(Map<String, Object> result) {
        Object insufficientDates = result.get("insufficientDates");
        if (insufficientDates instanceof List) {
            List<?> dates = (List<?>) insufficientDates;
            for (Object dateInfo : dates) {
                if (dateInfo instanceof Map) {
                    Map<?, ?> dateMap = (Map<?, ?>) dateInfo;
                    if ("not_exists".equals(dateMap.get("reason"))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * 重建缺失的库存数据
     */
    private void rebuildMissingInventory(Long hotelId, Long roomTypeId, LocalDate checkIn, LocalDate checkOutExclusive) {

        
        // 查询数据库中的库存数据
        List<RoomInventoryEntity> entities = roomInventoryEntityMapper.selectByDateRange(
            hotelId, roomTypeId, checkIn, checkOutExclusive.minusDays(1)
        );
        
        // 验证库存数据完整性
        validateInventoryEntities(entities, hotelId, roomTypeId, checkIn, checkOutExclusive);
        
        // 同步到Redis
        hotelRoomInventoryRedisService.syncRangeFromEntities(entities);

    }

    /**
     * 验证库存实体数据的完整性
     */
    private void validateInventoryEntities(List<RoomInventoryEntity> entities, 
                                          Long hotelId, Long roomTypeId, 
                                          LocalDate checkIn, LocalDate checkOutExclusive) {
        Map<LocalDate, RoomInventoryEntity> byDate = new HashMap<>();
        for (RoomInventoryEntity entity : entities) {
            byDate.put(entity.getSaleDate(), entity);
        }
        
        // 检查所有日期是否都有库存数据
        for (LocalDate d = checkIn; d.isBefore(checkOutExclusive); d = d.plusDays(1)) {
            if (!byDate.containsKey(d)) {
                throw new BusinessException("日期 " + d + " 未维护库存日历");
            }
            
            RoomInventoryEntity entity = byDate.get(d);
            if (entity.getStatus() == null || entity.getStatus() != 1) {
                throw new BusinessException("日期 " + d + " 库存未开放售卖");
            }
        }
    }

    /**
     * 获取错误消息
     */
    private String getErrorMessage(Map<String, Object> result) {
        Object message = result.get("message");
        if (message != null) {
            return String.valueOf(message);
        }
        
        Object err = result.get("err");
        if (err != null) {
            return String.valueOf(err);
        }
        
        return "库存操作失败";
    }

    /**
     * Redis 已成功扣减后的 DB 落库：按行条件更新（available &gt;= qty），与 Lua 侧 CAS 形成双保险。
     * 线程安全
     * @param hotelId 酒店ID
     * @param roomTypeId 房型ID
     * @param checkIn 入住日期
     * @param checkOutExclusive 离店日期（不包含）
     * @param roomQty 预订间数
     */
    private void persistDeductToDatabase(Long hotelId, Long roomTypeId, LocalDate checkIn, LocalDate checkOutExclusive, int roomQty) {
        for (LocalDate d = checkIn; d.isBefore(checkOutExclusive); d = d.plusDays(1)) {
            RoomInventoryEntity fresh = roomInventoryEntityMapper.selectOne(new LambdaQueryWrapper<RoomInventoryEntity>()
                    .eq(RoomInventoryEntity::getHotelId, hotelId)
                    .eq(RoomInventoryEntity::getRoomTypeId, roomTypeId)
                    .eq(RoomInventoryEntity::getSaleDate, d));
            if (fresh == null) {
                throw new BusinessException("库存记录不存在: " + d);
            }
            if (fresh.getStatus() == null || fresh.getStatus() != 1) {
                throw new BusinessException("日期 " + d + " 库存状态已变更");
            }
            UpdateWrapper<RoomInventoryEntity> uw = new UpdateWrapper<>();
            uw.setSql("available_count = available_count - " + roomQty + " , locked_count = locked_count + " + roomQty +  " , version = IFNULL(version, 0) + 1")
                    .eq("id", fresh.getId())
                    .eq("hotel_id", hotelId)
                    .ge("available_count", roomQty)
                    .eq("status", 1);
            int updated = roomInventoryEntityMapper.update(null, uw);
            if (updated != 1) {
                throw new BusinessException("日期 " + d + " 落库失败，请重试");
            }
        }
    }
     /**
     * 恢复房间库存
     * @param hotelId 酒店ID
     * @param roomTypeId 房型ID
     * @param checkIn 入住日期
     * @param checkOutExclusive 离店日期（不包含）
     * @param roomQty 预订间数
     */
    @Override
    public void restoreInventoryForStay(Long hotelId, Long roomTypeId, LocalDate checkIn, LocalDate checkOutExclusive, int roomQty) {
        if (hotelId == null || roomTypeId == null || roomQty <= 0 || checkIn == null || checkOutExclusive == null
                || !checkOutExclusive.isAfter(checkIn)) {
            return;
        }
        LocalDate lastNight = checkOutExclusive.minusDays(1);
        for (LocalDate d = checkIn; d.isBefore(checkOutExclusive); d = d.plusDays(1)) {
            RoomInventoryEntity fresh = roomInventoryEntityMapper.selectOne(new LambdaQueryWrapper<RoomInventoryEntity>()
                    .eq(RoomInventoryEntity::getHotelId, hotelId)
                    .eq(RoomInventoryEntity::getRoomTypeId, roomTypeId)
                    .eq(RoomInventoryEntity::getSaleDate, d));
            if (fresh == null) {
                continue;
            }
            UpdateWrapper<RoomInventoryEntity> uw = new UpdateWrapper<>();
            uw.setSql("available_count = LEAST(IFNULL(total_count, 2147483647), available_count + " + roomQty + " , locked_count = locked_count - " + roomQty +  " , version = IFNULL(version, 0) + 1")
                    .eq("id", fresh.getId())
                    .eq("hotel_id", hotelId);
            roomInventoryEntityMapper.update(null, uw);
        }
        List<RoomInventoryEntity> refreshed = roomInventoryEntityMapper.selectByDateRange(hotelId, roomTypeId, checkIn, lastNight);
        hotelRoomInventoryRedisService.syncRangeFromEntities(refreshed);
    }
}