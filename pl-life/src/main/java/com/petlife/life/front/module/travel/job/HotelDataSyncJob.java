package com.petlife.life.front.module.travel.job;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petlife.life.front.module.travel.constants.PayOrderStatus;
import com.petlife.life.front.module.travel.constants.ServiceProviderTypeConstants;
import com.petlife.life.front.module.travel.domain.entity.HotelEntity;
import com.petlife.life.front.module.travel.domain.entity.ProductOrderEntity;
import com.petlife.life.front.module.travel.domain.entity.ProductReviewEntity;
import com.petlife.life.front.module.travel.service.HotelIService;
import com.petlife.life.front.module.travel.service.ProductOrderIService;
import com.petlife.life.front.module.travel.service.ProductReviewIService;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 酒店数据同步任务
 * 用于定时同步酒店数据、清理过期数据等
 */
@Slf4j
@Component
public class HotelDataSyncJob {

    @Autowired
    private HotelIService hotelIService;

    @Autowired
    private ProductOrderIService productOrderIService;

    @Autowired
    private ProductReviewIService productReviewIService;

    @XxlJob("syncHotelRating")
    public void syncHotelRating() {
        try {
            XxlJobHelper.log("开始执行酒店评分同步任务");
            List<HotelEntity> hotels = hotelIService.lambdaQuery()
                    .eq(HotelEntity::getStatus, 1)
                    .list();
            if (hotels.isEmpty()) {
                XxlJobHelper.log("没有需要同步评分的酒店");
                return;
            }

            for (HotelEntity hotel : hotels) {
                Long hotelId = hotel.getId();
                List<ProductOrderEntity> productOrders = productOrderIService.getBaseMapper().selectList(
                        new LambdaQueryWrapper<ProductOrderEntity>().
                                eq(ProductOrderEntity::getTypeId, ServiceProviderTypeConstants.HOTEL)
                                .eq(ProductOrderEntity::getStatus, PayOrderStatus.PAID)
                                .eq(ProductOrderEntity::getProviderId, hotelId)
                );
                List<Long> orderIds = productOrders.stream().map(productOrder -> productOrder.getId()).collect(Collectors.toList());
                if (orderIds.isEmpty()) {
                    continue;
                }
                List<ProductReviewEntity> productReviews = productReviewIService.getBaseMapper().selectList(
                        new LambdaQueryWrapper<ProductReviewEntity>().
                                in(ProductReviewEntity::getOrderId, orderIds)
                );
                hotel.setRating(BigDecimal.valueOf(productReviews.stream()
                        .mapToDouble(ProductReviewEntity::getRating).average().orElse(0)));
            }
        }catch (Exception e) {
            XxlJobHelper.log("酒店评分同步任务异常: {}", e.getMessage());
            throw e;
        }
        XxlJobHelper.log("酒店评分同步任务完成");
    }

    /**
     * 同步酒店经纬度信息
     * 定时任务：每天凌晨2点执行
     */
    @XxlJob("syncHotelCoordinates")
    public void syncHotelCoordinates() {
        try {
            XxlJobHelper.log("开始执行酒店经纬度同步任务");

            // 获取需要同步经纬度的酒店列表（经纬度为空的酒店）
            List<HotelEntity> hotels = hotelIService.lambdaQuery()
                    .isNull(HotelEntity::getLatitude)
                    .or()
                    .isNull(HotelEntity::getLongitude)
                    .list();

            if (hotels.isEmpty()) {
                XxlJobHelper.log("没有需要同步经纬度的酒店");
                return;
            }

            int successCount = 0;
            int failCount = 0;

            for (HotelEntity hotel : hotels) {
                try {
                    // 这里可以调用地图API获取经纬度
                    // 示例：调用第三方地图服务获取经纬度
                    boolean result = updateHotelCoordinates(hotel);
                    if (result) {
                        successCount++;
                        XxlJobHelper.log("酒店 {} 经纬度同步成功", hotel.getName());
                    } else {
                        failCount++;
                        XxlJobHelper.log("酒店 {} 经纬度同步失败", hotel.getName());
                    }
                } catch (Exception e) {
                    failCount++;
                    XxlJobHelper.log("酒店 {} 经纬度同步异常: {}", hotel.getName(), e.getMessage());
                }
            }

            XxlJobHelper.log("酒店经纬度同步任务完成，成功：{}，失败：{}", successCount, failCount);

        } catch (Exception e) {
            XxlJobHelper.log("酒店经纬度同步任务异常: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * 清理过期酒店数据
     * 定时任务：每周日凌晨1点执行
     */
    @XxlJob("cleanExpiredHotelData")
    public void cleanExpiredHotelData() {
        try {
            XxlJobHelper.log("开始执行过期酒店数据清理任务");

            // 清理30天前下架的酒店数据
            LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);


        } catch (Exception e) {
            XxlJobHelper.log("过期酒店数据清理任务异常: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * 酒店数据统计报告
     * 定时任务：每天凌晨3点执行
     */
    @XxlJob("hotelDataReport")
    public void hotelDataReport() {
        try {
            XxlJobHelper.log("开始执行酒店数据统计报告任务");

            // 统计酒店总数
            long totalHotels = hotelIService.count();

            // 统计正常营业的酒店数
            long activeHotels = hotelIService.lambdaQuery()
                    .eq(HotelEntity::getStatus, 1)
                    .count();

            // 统计允许带宠物的酒店数
            long petFriendlyHotels = hotelIService.lambdaQuery()
                    .eq(HotelEntity::getIsPetFriendly, true)
                    .count();

            XxlJobHelper.log("酒店数据统计报告：");
            XxlJobHelper.log("总酒店数：{}", totalHotels);
            XxlJobHelper.log("正常营业酒店数：{}", activeHotels);
            XxlJobHelper.log("允许带宠物酒店数：{}", petFriendlyHotels);
            XxlJobHelper.log("酒店数据统计报告任务完成");

        } catch (Exception e) {
            XxlJobHelper.log("酒店数据统计报告任务异常: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * 更新酒店经纬度
     */
    private boolean updateHotelCoordinates(HotelEntity hotel) {
        // 这里实现具体的经纬度获取逻辑
        // 可以调用高德地图、百度地图等第三方服务
        // 示例代码：

        // String address = hotel.getProvince() + hotel.getCity() + hotel.getDistrict() + hotel.getAddress();
        // Map<String, BigDecimal> coordinates = mapService.getCoordinates(address);
        // if (coordinates != null) {
        //     hotel.setLatitude(coordinates.get("latitude"));
        //     hotel.setLongitude(coordinates.get("longitude"));
        //     return hotelIService.updateById(hotel);
        // }

        // 暂时返回true，实际项目中需要实现具体逻辑
        return true;
    }
}