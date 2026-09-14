package com.petlife.life.front.module.travel.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.travel.domain.dto.HotelAddForm;
import com.petlife.life.front.module.travel.domain.dto.HotelUpdateForm;
import com.petlife.life.front.module.travel.domain.dto.ProductOrderDTO;
import com.petlife.life.front.module.travel.domain.dto.RoomTypeDTO;
import com.petlife.life.front.module.travel.domain.entity.HotelEntity;
import com.petlife.life.front.module.travel.domain.query.HotelQuery;
import com.petlife.life.front.module.travel.domain.vo.HotelVO;
import com.petlife.life.front.module.travel.domain.vo.ProductOrderVO;

public interface HotelIService extends IService<HotelEntity> {
     ResponseDTO<Boolean> registerHotel(HotelAddForm form) ;
     ResponseDTO<Boolean> deleteHotel(Long hotelId, Long userId);

     ResponseDTO<Boolean> updateHotel(HotelUpdateForm updateForm);

     ResponseDTO<Boolean> addRoomType(RoomTypeDTO form);

     ResponseDTO<ProductOrderVO> bookRoom(ProductOrderDTO orderDTO);

     /**
      * 酒店分页条件查询（使用Redis缓存）
      */
     ResponseDTO<PageResult<HotelVO>> searchHotelsWithCache(HotelQuery query);

     /**
      * 根据ID获取酒店详情（使用Redis缓存）
      */
     ResponseDTO<HotelVO> getHotelByIdWithCache(Long id);


     /**
      * 获取酒店缓存统计信息
      */
     ResponseDTO<Object> getHotelCacheStats();



}