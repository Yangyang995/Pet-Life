package com.petlife.life.front.module.travel.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.travel.domain.dto.RoomInventoryAddBatchForm;
import com.petlife.life.front.module.travel.domain.dto.RoomInventoryAddForm;
import com.petlife.life.front.module.travel.domain.entity.RoomInventoryEntity;

import java.time.LocalDate;

public interface RoomInventoryIService extends IService<RoomInventoryEntity> {
    /**
     * 初始化房间库存,价格以房间基础价格为准
     * @param dto 房间库存DTO对象
     * @return 是否成功
     */
    ResponseDTO<Boolean> addRoomInventory(RoomInventoryAddForm dto);

    ResponseDTO<Boolean> addBatchRoomInventory(RoomInventoryAddBatchForm dto);

    /**
     * 按表单逐日更新房价日历：可改价、状态、总库存；下调总库存时保证不低于已占用量（total - available）。
     */
    ResponseDTO<Boolean> updateRoomInventory(RoomInventoryAddForm form);

    /**
     * 对 [checkIn, checkOut) 每一日：先 Redis+Lua（按 DB 快照做 CAS）原子扣减，再写回 DB；失败时回滚 Redis。
     */
    void deductInventoryForStay(Long hotelId, Long roomTypeId, LocalDate checkIn, LocalDate checkOutExclusive, int roomQty);

    /**
     * 将区间内 DB 库存写入 Redis，用于定时任务、发版后或运营手动预热。
     */
    void warmInventoryCache(Long hotelId, Long roomTypeId, LocalDate startInclusive, LocalDate endInclusive);

    /**
     * 取消未支付订单时恢复 [checkIn, checkOut) 各日库存，并刷新 Redis 缓存。
     */
    void restoreInventoryForStay(Long hotelId, Long roomTypeId, LocalDate checkIn, LocalDate checkOutExclusive, int roomQty);
}
