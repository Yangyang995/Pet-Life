package com.petlife.base.job;

import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.lang.management.OperatingSystemMXBean;
import java.text.DecimalFormat;

/**
 * 系统监控定时任务
 * 用于监控系统资源使用情况、应用健康状态等
 */
@Slf4j
@Component
public class SystemMonitorJob {

    private static final DecimalFormat df = new DecimalFormat("0.00");

    /**
     * 系统资源监控
     * 定时任务：每5分钟执行一次
     */
    @XxlJob("systemResourceMonitor")
    public void systemResourceMonitor() {
        try {
            XxlJobHelper.log("开始执行系统资源监控任务");
            
            // 获取内存使用情况
            MemoryMXBean memoryMXBean = ManagementFactory.getMemoryMXBean();
            MemoryUsage heapMemoryUsage = memoryMXBean.getHeapMemoryUsage();
            MemoryUsage nonHeapMemoryUsage = memoryMXBean.getNonHeapMemoryUsage();
            
            // 获取系统负载
            OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
            
            // 计算内存使用率
            double heapUsageRate = (double) heapMemoryUsage.getUsed() / heapMemoryUsage.getMax() * 100;
            double nonHeapUsageRate = (double) nonHeapMemoryUsage.getUsed() / nonHeapMemoryUsage.getMax() * 100;
            
            XxlJobHelper.log("系统资源监控报告：");
            XxlJobHelper.log("堆内存使用：{} MB / {} MB ({}%)", 
                    bytesToMB(heapMemoryUsage.getUsed()), 
                    bytesToMB(heapMemoryUsage.getMax()), 
                    df.format(heapUsageRate));
            XxlJobHelper.log("非堆内存使用：{} MB / {} MB ({}%)", 
                    bytesToMB(nonHeapMemoryUsage.getUsed()), 
                    bytesToMB(nonHeapMemoryUsage.getMax()), 
                    df.format(nonHeapUsageRate));
            XxlJobHelper.log("系统负载：{}", osBean.getSystemLoadAverage());
            XxlJobHelper.log("可用处理器数：{}", osBean.getAvailableProcessors());
            
            // 内存使用率超过90%时告警
            if (heapUsageRate > 90 || nonHeapUsageRate > 90) {
                XxlJobHelper.log("警告：内存使用率过高！");
            }
            
            XxlJobHelper.log("系统资源监控任务完成");
            
        } catch (Exception e) {
            XxlJobHelper.log("系统资源监控任务异常: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * 应用健康检查
     * 定时任务：每分钟执行一次
     */
    @XxlJob("applicationHealthCheck")
    public void applicationHealthCheck() {
        try {
            XxlJobHelper.log("开始执行应用健康检查任务");
            
            // 检查数据库连接
            boolean dbConnected = checkDatabaseConnection();
            
            // 检查Redis连接
            boolean redisConnected = checkRedisConnection();
            
            // 检查其他关键服务连接
            boolean otherServicesConnected = checkOtherServices();
            
            XxlJobHelper.log("应用健康检查报告：");
            XxlJobHelper.log("数据库连接：{}", dbConnected ? "正常" : "异常");
            XxlJobHelper.log("Redis连接：{}", redisConnected ? "正常" : "异常");
            XxlJobHelper.log("其他服务连接：{}", otherServicesConnected ? "正常" : "异常");
            
            if (dbConnected && redisConnected && otherServicesConnected) {
                XxlJobHelper.log("应用健康状态：正常");
            } else {
                XxlJobHelper.log("警告：应用健康状态异常！");
            }
            
            XxlJobHelper.log("应用健康检查任务完成");
            
        } catch (Exception e) {
            XxlJobHelper.log("应用健康检查任务异常: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * 业务数据备份提醒
     * 定时任务：每天凌晨6点执行
     */
    @XxlJob("dataBackupReminder")
    public void dataBackupReminder() {
        try {
            XxlJobHelper.log("开始执行业务数据备份提醒任务");
            
            // 检查最近一次备份时间
            // 这里可以查询数据库中的备份记录
            
            XxlJobHelper.log("业务数据备份提醒：");
            XxlJobHelper.log("建议定期备份以下数据：");
            XxlJobHelper.log("- 用户数据");
            XxlJobHelper.log("- 订单数据");
            XxlJobHelper.log("- 酒店数据");
            XxlJobHelper.log("- 价格日历数据");
            XxlJobHelper.log("请确保数据备份的完整性和安全性");
            
            XxlJobHelper.log("业务数据备份提醒任务完成");
            
        } catch (Exception e) {
            XxlJobHelper.log("业务数据备份提醒任务异常: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * 字节转换为MB
     */
    private String bytesToMB(long bytes) {
        return df.format(bytes / 1024.0 / 1024.0);
    }

    /**
     * 检查数据库连接（示例方法）
     */
    private boolean checkDatabaseConnection() {
        try {
            // 这里实现数据库连接检查逻辑
            // 可以执行一个简单的查询来验证连接
            // 示例：执行 SELECT 1
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 检查Redis连接（示例方法）
     */
    private boolean checkRedisConnection() {
        try {
            // 这里实现Redis连接检查逻辑
            // 可以执行一个简单的Redis命令来验证连接
            // 示例：执行 PING
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 检查其他服务连接（示例方法）
     */
    private boolean checkOtherServices() {
        try {
            // 这里实现其他关键服务的连接检查
            // 例如：邮件服务、文件存储服务等
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}