package com.petlife.life.front.module.travel.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.util.CacheClient;
import com.petlife.base.common.util.PageUtil;
import com.petlife.base.common.util.RedisIdWorker;
import com.petlife.base.handler.BusinessException;
import com.petlife.life.front.module.payment.service.TravelOrderPaymentPublisher;
import com.petlife.life.front.module.travel.constants.ServiceProviderTypeConstants;
import com.petlife.life.front.module.travel.domain.dto.ProductOrderDTO;
import com.petlife.life.front.module.travel.domain.entity.HotelEntity;
import com.petlife.life.front.module.travel.domain.entity.ProductOrderEntity;
import com.petlife.life.front.module.travel.domain.entity.RoomInventoryEntity;
import com.petlife.life.front.module.travel.domain.entity.RoomTypeEntity;
import com.petlife.life.front.module.travel.domain.enums.TravelOrderStatus;
import com.petlife.life.front.module.travel.domain.vo.HotelVO;
import com.petlife.life.front.module.travel.domain.vo.ProductOrderVO;
import com.petlife.life.front.module.travel.domain.vo.RoomTypeVO;
import com.petlife.life.front.module.travel.mapper.HotelMapper;
import com.petlife.life.front.module.travel.mapper.HotelRoomMapper;
import com.petlife.life.front.module.travel.mapper.ProductOrderMapper;
import com.petlife.life.front.module.travel.mapper.RoomInventoryEntityMapper;
import com.petlife.life.front.module.travel.service.ProductOrderIService;
import com.petlife.life.front.module.travel.service.RoomInventoryIService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductOrderIServiceImpl extends ServiceImpl<ProductOrderMapper, ProductOrderEntity> implements ProductOrderIService {

    private static final int ORDER_HOLD_MINUTES = 30;
    private static final String ORDER_KEY_PREFIX = "travel:order:";

    private final RedisIdWorker redisIdWorker;
    private final HotelMapper hotelMapper;
    private final HotelRoomMapper hotelRoomMapper;
    private final RoomInventoryEntityMapper roomInventoryEntityMapper;
    private final RoomInventoryIService roomInventoryIService;
    private final TravelOrderPaymentPublisher travelOrderPaymentPublisher;
    private final CacheClient cacheClient;

    @Override
    public ProductOrderVO saveHotelBookingOrder(ProductOrderDTO dto, Long userId) {
        String orderNo = String.valueOf(redisIdWorker.nextId("product_order"));
        LocalDateTime now = LocalDateTime.now();
        ProductOrderEntity entity = new ProductOrderEntity();
        entity.setOrderNo(orderNo);
        entity.setProductId(dto.getProductId());
        entity.setUserId(userId);
        entity.setProductCount(dto.getProductCount());
        entity.setPersonNum(dto.getPersonNum());
        entity.setCheckInTime(dto.getCheckInDate().atStartOfDay());
        entity.setCheckOutTime(dto.getCheckOutDate().atStartOfDay());
        if (dto.getHasPet() != null) {
            entity.setHasPet(dto.getHasPet() == 1);
        }
        entity.setUserNote(dto.getUserNote());
        entity.setTotalAmount(dto.getTotalAmount());
        entity.setDiscountAmount(BigDecimal.ZERO);
        entity.setActualAmount(null);
        entity.setStatus(TravelOrderStatus.UNPAID);
        entity.setExpireTime(now.plusMinutes(ORDER_HOLD_MINUTES));
        entity.setCreateTime(now);
        entity.setUpdateTime(now);
        if (!save(entity)) {
            throw new BusinessException("订单创建失败");
        }
        return toVoBasic(entity);
    }

    @Override
    public ProductOrderVO getDetailForUser(String orderNo, Long userId) {
        ProductOrderEntity entity = cacheClient.queryWithPassThrough(ORDER_KEY_PREFIX , orderNo ,  ProductOrderEntity.class, (orderNo1) -> getOne(new LambdaQueryWrapper<ProductOrderEntity>()
                    .eq(ProductOrderEntity::getOrderNo, orderNo)
                    .eq(ProductOrderEntity::getUserId, userId)
        ), 2L, TimeUnit.HOURS);
        if(entity == null) {
            throw new BusinessException("在·try一try");
        }
        return toVoDetail(entity);
    }

    @Override
    public PageResult<ProductOrderVO> pageMyOrders(Long userId, Integer status, long current, long size) {
        LambdaQueryWrapper<ProductOrderEntity> q = new LambdaQueryWrapper<ProductOrderEntity>()
                .eq(ProductOrderEntity::getUserId, userId)
                .eq(status != null, ProductOrderEntity::getStatus, status)
                .orderByDesc(ProductOrderEntity::getCreateTime);
        Page<ProductOrderEntity> page = new Page<>(current, size);
        Page<ProductOrderEntity> raw = page(page, q);

        List<ProductOrderVO> records = raw.getRecords().stream().map(this::toVoBasic).collect(Collectors.toList());
        return PageUtil.convert2PageResult(raw, records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelUnpaid(String orderNo, Long userId, Integer typeId) {
        ProductOrderEntity entity = getOne(new LambdaQueryWrapper<ProductOrderEntity>()
                .eq(ProductOrderEntity::getOrderNo, orderNo)
                .eq(ProductOrderEntity::getUserId, userId));
        if (entity == null) {
            throw new BusinessException("订单不存在");
        }
        if (entity.getStatus() == null || entity.getStatus() != TravelOrderStatus.UNPAID) {
            throw new BusinessException("仅待支付订单可取消");
        }

        if(typeId == ServiceProviderTypeConstants.HOTEL){
            Long hotelId = resolveHotelIdForRoomOrder(entity.getProductId(),
                    entity.getCheckInTime() != null ? entity.getCheckInTime().toLocalDate() : null);
            if (hotelId == null) {
                throw new BusinessException("无法解析酒店库存，请稍后重试或联系客服");
            }
            roomInventoryIService.restoreInventoryForStay(
                    hotelId,
                    entity.getProductId(),
                    entity.getCheckInTime().toLocalDate(),
                    entity.getCheckOutTime().toLocalDate(),
                    entity.getProductCount());
            entity.setStatus(TravelOrderStatus.CANCELLED);
            entity.setUpdateTime(LocalDateTime.now());
            if (!updateById(entity)) {
                throw new BusinessException("取消订单失败");
            }
        }

    }

    @Override
    public void submitTravelOrderPayment(String orderNo, Long userId, BigDecimal actualAmountOrNull) {
        ProductOrderEntity entity = getOne(new LambdaQueryWrapper<ProductOrderEntity>()
                .eq(ProductOrderEntity::getOrderNo, orderNo)
                .eq(ProductOrderEntity::getUserId, userId));
        if (entity == null) {
            throw new BusinessException("订单不存在");
        }
        if (entity.getStatus() == null || entity.getStatus() != TravelOrderStatus.UNPAID) {
            throw new BusinessException("订单不可发起支付");
        }
        travelOrderPaymentPublisher.publishPaymentRequest(orderNo, userId, actualAmountOrNull);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyPaymentSuccess(String orderNo, Long userId, BigDecimal actualAmountOrNull) {
        ProductOrderEntity entity = getOne(new LambdaQueryWrapper<ProductOrderEntity>()
                .eq(ProductOrderEntity::getOrderNo, orderNo)
                .eq(ProductOrderEntity::getUserId, userId));
        if (entity == null) {
            return;
        }
        if (entity.getStatus() == null || entity.getStatus() != TravelOrderStatus.UNPAID) {
            return;
        }
        BigDecimal pay = actualAmountOrNull != null ? actualAmountOrNull : entity.getTotalAmount();
        if (pay == null) {
            return;
        }
        entity.setStatus(TravelOrderStatus.PAID);
        entity.setActualAmount(pay);
        entity.setPayTime(LocalDateTime.now());
        entity.setUpdateTime(LocalDateTime.now());
        updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completePaid(String orderNo, Long userId) {
        ProductOrderEntity entity = getOne(new LambdaQueryWrapper<ProductOrderEntity>()
                .eq(ProductOrderEntity::getOrderNo, orderNo)
                .eq(ProductOrderEntity::getUserId, userId));
        if (entity == null) {
            throw new BusinessException("订单不存在");
        }
        if (entity.getStatus() == null || entity.getStatus() != TravelOrderStatus.PAID) {
            throw new BusinessException("仅已支付订单可完成");
        }
        entity.setStatus(TravelOrderStatus.COMPLETED);
        entity.setUpdateTime(LocalDateTime.now());
        if (!updateById(entity)) {
            throw new BusinessException("完成订单失败");
        }
    }

    public void cancelOrder(Long orderId,Integer typeID){
        ProductOrderEntity order = this.getOne(new LambdaQueryWrapper<ProductOrderEntity>()
                .eq(ProductOrderEntity::getId, orderId)
                .eq(ProductOrderEntity::getTypeId, typeID)
        );
        if (order == null) {
            return;
        }
        if (order.getStatus() == null || order.getStatus() != TravelOrderStatus.UNPAID) {
            return;
        }
        if(typeID == 1){
            roomInventoryIService.restoreInventoryForStay(
                    order.getProviderId(),
                    order.getProductId(),
                    order.getCheckInTime().toLocalDate(),
                    order.getCheckOutTime().toLocalDate(),
                    order.getProductCount());
        }else{

        }
    }

    private Long resolveHotelIdForRoomOrder(Long roomTypeId, LocalDate checkInDate) {
        if (roomTypeId == null || checkInDate == null) {
            return null;
        }
        RoomInventoryEntity row = roomInventoryEntityMapper.selectOne(new LambdaQueryWrapper<RoomInventoryEntity>()
                .eq(RoomInventoryEntity::getRoomTypeId, roomTypeId)
                .eq(RoomInventoryEntity::getSaleDate, checkInDate)
                .last("LIMIT 1"));
        return row != null ? row.getHotelId() : null;
    }

    private ProductOrderVO toVoBasic(ProductOrderEntity e) {
        ProductOrderVO vo = new ProductOrderVO();
        vo.setId(e.getId());
        vo.setOrderNo(e.getOrderNo());
        vo.setProductId(e.getProductId());
        vo.setUserId(e.getUserId());
        vo.setProductCount(e.getProductCount());
        vo.setPersonNum(e.getPersonNum());
        if (e.getCheckInTime() != null) {
            vo.setCheckInDate(e.getCheckInTime().toLocalDate());
            vo.setCheckInTime(e.getCheckInTime());
        }
        if (e.getCheckOutTime() != null) {
            vo.setCheckOutDate(e.getCheckOutTime().toLocalDate());
            vo.setCheckOutTime(e.getCheckOutTime());
        }
        vo.setHasPet(e.getHasPet());
        vo.setUserNote(e.getUserNote());
        vo.setTotalAmount(e.getTotalAmount());
        vo.setDiscountAmount(e.getDiscountAmount());
        vo.setActualAmount(e.getActualAmount());
        vo.setStatus(e.getStatus());
        vo.setExpireTime(e.getExpireTime());
        vo.setPayTime(e.getPayTime());
        vo.setCreatedTime(e.getCreateTime());
        vo.setUpdatedTime(e.getUpdateTime());
        return vo;
    }

    private ProductOrderVO toVoDetail(ProductOrderEntity e) {
        ProductOrderVO vo = toVoBasic(e);
        Long hotelId = resolveHotelIdForRoomOrder(e.getProductId(),
                e.getCheckInTime() != null ? e.getCheckInTime().toLocalDate() : null);
        vo.setHotelId(hotelId);
        if (hotelId != null) {
            HotelEntity hotel = hotelMapper.selectById(hotelId);
            if (hotel != null) {
                HotelVO hv = new HotelVO();
                BeanUtil.copyProperties(hotel, hv);
                vo.setHotelInfo(hv);
            }
        }
        if (e.getProductId() != null) {
            RoomTypeEntity room = hotelRoomMapper.selectById(e.getProductId());
            if (room != null) {
                RoomTypeVO rv = new RoomTypeVO();
                rv.setId(room.getId());
                rv.setHotelId(hotelId);
                rv.setRoomName(room.getRoomName());
                rv.setBedType(room.getBedType());
                rv.setBasePrice(room.getBasePrice());
                rv.setDescription(room.getDescription());
                rv.setMaxPeople(room.getMaxPeople());
                rv.setPicture(room.getPicture());
                rv.setPicture(Collections.singletonList(room.getPicture().toString()));
                rv.setStatus(room.getStatus());
                vo.setProductInfo(rv);
            }
        }
        return vo;
    }
}
