package com.petlife.life.front.module.travel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petlife.life.front.module.travel.domain.entity.RoomInventoryEntity;
import com.petlife.life.front.module.travel.domain.vo.RoomInventoryStatsVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface RoomInventoryEntityMapper extends BaseMapper<RoomInventoryEntity> {
    
    /**
     * 查询指定日期范围内的房间库存记录
     * @param roomTypeId 房间类型ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 符合条件的库存记录列表
     */
    List<RoomInventoryEntity> selectByDateRange(@Param("hotelId") Long hotelId,
                                               @Param("roomTypeId") Long roomTypeId,
                                               @Param("startDate") LocalDate startDate,
                                               @Param("endDate") LocalDate endDate);

    List<RoomInventoryStatsVO> selectGroupByRoomTypeId(@Param("hotelId") Long hotelId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}