//package com.petlife.life.front.module.travel.job;
//
//import com.petlife.life.front.module.travel.domain.entity.ProductOrderEntity;
//import com.petlife.life.front.module.travel.service.ProductOrderIService;
//import com.xxl.job.core.context.XxlJobHelper;
//import com.xxl.job.core.handler.annotation.XxlJob;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import java.time.LocalDateTime;
//
///**
// * 订单清理定时任务
// * 用于清理过期订单、处理超时未支付订单等
// */
//@Slf4j
//@Component
//public class OrderCleanupJob {
//
//    @Autowired
//    private ProductOrderIService productOrderIService;
//
//    /**
//     * 清理超时未支付订单
//     * 定时任务：每分钟执行一次
//     */
//    @XxlJob("cleanTimeoutOrders")
//    public void cleanTimeoutOrders() {
//        try {
//            XxlJobHelper.log("开始执行超时未支付订单清理任务");
//
//            // 设置订单超时时间（30分钟）
//            LocalDateTime timeoutTime = LocalDateTime.now().minusMinutes(30);
//
//
//
//        } catch (Exception e) {
//            XxlJobHelper.log("超时未支付订单清理任务异常: {}", e.getMessage());
//            throw e;
//        }
//    }
//
//    /**
//     * 清理已完成的历史订单
//     * 定时任务：每天凌晨4点执行
//     */
//    @XxlJob("cleanCompletedOrders")
//    public void cleanCompletedOrders() {
//        try {
//            XxlJobHelper.log("开始执行已完成历史订单清理任务");
//
//            // 清理30天前已完成的订单
//            LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
//
//
//            XxlJobHelper.log("已完成历史订单清理完成，共清理 {} 条订单", deleteCount);
//
//        } catch (Exception e) {
//            XxlJobHelper.log("已完成历史订单清理任务异常: {}", e.getMessage());
//            throw e;
//        }
//    }
//
//    /**
//     * 订单数据统计报告
//     * 定时任务：每天凌晨5点执行
//     */
//    @XxlJob("orderStatisticsReport")
//    public void orderStatisticsReport() {
//        try {
//            XxlJobHelper.log("开始执行订单数据统计报告任务");
//
//            // 统计总订单数
//            long totalOrders = productOrderIService.count();
//
//            // 统计今日订单数
//            long todayOrders = productOrderIService.lambdaQuery()
//                    .ge(ProductOrderEntity::getCreateTime, LocalDateTime.now().withHour(0).withMinute(0).withSecond(0))
//                    .count();
//
//            // 统计待支付订单数
//            long pendingOrders = productOrderIService.lambdaQuery()
//                    .eq(ProductOrderEntity::getStatus, 0)
//                    .count();
//
//            // 统计已完成订单数
//            long completedOrders = productOrderIService.lambdaQuery()
//                    .eq(ProductOrderEntity::getStatus, 2)
//                    .count();
//
//            XxlJobHelper.log("订单数据统计报告：");
//            XxlJobHelper.log("总订单数：{}", totalOrders);
//            XxlJobHelper.log("今日订单数：{}", todayOrders);
//            XxlJobHelper.log("待支付订单数：{}", pendingOrders);
//            XxlJobHelper.log("已完成订单数：{}", completedOrders);
//            XxlJobHelper.log("订单数据统计报告任务完成");
//
//        } catch (Exception e) {
//            XxlJobHelper.log("订单数据统计报告任务异常: {}", e.getMessage());
//            throw e;
//        }
//    }
//}