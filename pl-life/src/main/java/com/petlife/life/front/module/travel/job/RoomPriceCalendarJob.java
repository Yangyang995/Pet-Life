package com.petlife.life.front.module.travel.job;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petlife.life.front.module.travel.domain.entity.HotelEntity;
import com.petlife.life.front.module.travel.domain.entity.RoomInventoryEntity;
import com.petlife.life.front.module.travel.domain.entity.RoomTypeEntity;
import com.petlife.life.front.module.travel.mapper.RoomInventoryEntityMapper;
import com.petlife.life.front.module.travel.mapper.RoomTypeMapper;
import com.petlife.life.front.module.travel.service.HotelIService;
import com.petlife.life.front.module.travel.service.RoomInventoryIService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 房间价格日历定时任务
 * 用于自动生成价格日历、清理过期价格数据等
 */
@Slf4j
@Component
public class RoomPriceCalendarJob {

    @Autowired
    private RoomInventoryIService roomInventoryService;
    @Autowired
    private RoomInventoryEntityMapper roomInventoryEntityMapper;
    @Autowired
    private RoomTypeMapper roomTypeMapper;
    @Autowired
    private HotelIService hotelService;
    /**
     * 自动生成未来30天的价格日历
     * 定时任务：每天凌晨1点执行
     */
    @XxlJob("generateRoomInventory")
    public void generateRoomInventory() {
        // 未来30天
        LocalDate today = LocalDate.now();
        LocalDate futureDate = today.plusDays(30);

// 1️⃣ 查所有酒店
        List<Long> hotelIds = hotelService.list()
                .stream()
                .map(HotelEntity::getId)
                .collect(Collectors.toList());

        for (Long hotelId : hotelIds) {

            // 2️⃣ 查该酒店所有房型（一次查，避免N+1🔥）
            List<RoomInventoryEntity> inventoryEntities = roomInventoryEntityMapper.selectList(new LambdaQueryWrapper<RoomInventoryEntity>()
                    .eq(RoomInventoryEntity::getHotelId, hotelId)
            );
            if (inventoryEntities.isEmpty()) continue;

            // 3️⃣ 查已有库存（按房型分组）
            List<RoomInventoryEntity> inventoryList =
                    roomInventoryEntityMapper.selectList(new LambdaQueryWrapper<RoomInventoryEntity>()
                            .eq(RoomInventoryEntity::getHotelId, hotelId)
                            .between(RoomInventoryEntity::getSaleDate, today, futureDate)
                    );

            // 👉 转成 Map：roomTypeId -> 已存在日期集合
            Map<Long, Set<LocalDate>> existDateMap = inventoryList.stream()
                    .collect(Collectors.groupingBy(
                            RoomInventoryEntity::getRoomTypeId,
                            Collectors.mapping(RoomInventoryEntity::getSaleDate, Collectors.toSet())
                    ));

            // 4️⃣ 遍历房型补数据
            for (RoomInventoryEntity inventory : inventoryEntities) {

                Long roomTypeId = inventory.getRoomTypeId();
                RoomTypeEntity roomType = roomTypeMapper.selectById(roomTypeId);

                Set<LocalDate> existDates = existDateMap.getOrDefault(roomTypeId, new HashSet<>());

                List<RoomInventoryEntity> needInsertList = new ArrayList<>();

                // 5️⃣ 遍历30天
                for (LocalDate d = today; !d.isAfter(futureDate); d = d.plusDays(1)) {

                    // 👉 如果这一天不存在 → 补
                    if (!existDates.contains(d)) {

                        RoomInventoryEntity entity = new RoomInventoryEntity();
                        entity.setHotelId(hotelId);
                        entity.setRoomTypeId(roomTypeId);
                        entity.setSaleDate(d);

                        entity.setPrice(roomType.getBasePrice());
                        entity.setTotalCount(inventory.getTotalCount());
                        entity.setAvailableCount(inventory.getTotalCount());
                        entity.setLockedCount(0);
                        entity.setStatus(1);
                        needInsertList.add(entity);
                    }
                }
                // 6️⃣ 批量插入（重要🔥）
                if (!needInsertList.isEmpty()) {
                    roomInventoryService.saveBatch(needInsertList);
                }
            }
        }
    }








}