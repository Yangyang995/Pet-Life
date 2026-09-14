package com.petlife.life.front.module.travel.controller;


import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.base.handler.BusinessException;
import com.petlife.life.front.module.travel.domain.dto.*;
import com.petlife.life.front.module.travel.domain.query.HotelQuery;
import com.petlife.life.front.module.travel.domain.vo.HotelVO;
import com.petlife.life.front.module.travel.domain.vo.ProductOrderVO;
import com.petlife.life.front.module.travel.service.HotelIService;
import com.petlife.life.front.module.travel.service.RoomInventoryIService;
import com.petlife.life.front.module.user.domain.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@Tag(name = "酒店服務接口")
@RequestMapping("/hotel-service")
public class HotelServiceController {

    private final HotelIService hotelIService;
    private final RoomInventoryIService roomInventoryIService;

    @PostMapping("/register")
    @Operation(summary = "酒店服務註冊")
    public ResponseDTO<Boolean> register(@RequestBody HotelAddForm addForm) {
        return  hotelIService.registerHotel(addForm);
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "下架酒店服务")
    public ResponseDTO<Boolean> delete(@PathVariable("id") Long hotelId) {
        Long userId = getUserId();
        return hotelIService.deleteHotel(hotelId, userId);
    }


    @PostMapping("/update")
    @Operation(summary = "更新酒店服務")
    public ResponseDTO<Boolean> update(@RequestBody HotelUpdateForm updateForm) {
        return hotelIService.updateHotel(updateForm);
    }

    @PostMapping("/addRoom")
    @Operation(summary = "添加酒店房间类型")
    public ResponseDTO<Boolean> addRoomType(@RequestBody RoomTypeDTO roomTypeDTO) {
        return hotelIService.addRoomType(roomTypeDTO);
    }

    @PostMapping("/initInventory")
    @Operation(summary = "设置酒店房间价格库存日历")
    public ResponseDTO<Boolean> initInventory(@RequestBody RoomInventoryAddForm roomInventoryaddForm) {
        return roomInventoryIService.addRoomInventory(roomInventoryaddForm);
    }

    @PutMapping("/updateInventory")
    @Operation(summary = "更新酒店房间价格库存日历")
    public ResponseDTO<Boolean> updateInventory(@RequestBody RoomInventoryAddForm roomInventoryaddForm) {
        return roomInventoryIService.updateRoomInventory(roomInventoryaddForm);
    }

    @PostMapping("/bookRoom")
    @Operation(summary = "预订酒店房间")
    public ResponseDTO<ProductOrderVO> bookRoom(@RequestBody  ProductOrderDTO orderDTO) {
        return hotelIService.bookRoom(orderDTO);
    }


    @GetMapping("/search")
    @Operation(summary = "酒店分页条件查询（使用Redis缓存）")
    public ResponseDTO<PageResult<HotelVO>> searchHotels(
            @RequestBody HotelQuery query
         ) {
        return hotelIService.searchHotelsWithCache(query);
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取酒店详情（使用Redis缓存）")
    public ResponseDTO<HotelVO> getHotelById(@PathVariable("id") Long hotelId) {
        return hotelIService.getHotelByIdWithCache(hotelId);
    }

    @GetMapping("/cacheStats")
    @Operation(summary = "获取酒店缓存统计信息")
    public ResponseDTO<Object> getCacheStats() {
        return hotelIService.getHotelCacheStats();
    }

    private Long getUserId() {
        UserVO user = UserHolder.getUser();
        if(user == null) throw new BusinessException("用户未登录");
        return user.getId();
    }

}