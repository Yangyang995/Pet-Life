package com.petlife.base.util;

import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import lombok.extern.slf4j.Slf4j;

/**
 * XXL-Job工具类
 * 提供任务执行的通用工具方法
 */
@Slf4j
public class XxlJobUtil {

    /**
     * 执行任务并处理异常
     */
    public static ReturnT<String> executeJob(JobExecutor executor, String jobName) {
        long startTime = System.currentTimeMillis();

        try {
            XxlJobHelper.log("开始执行任务: {}", jobName);

            // 执行任务
            executor.execute();

            long costTime = System.currentTimeMillis() - startTime;
            XxlJobHelper.log("任务执行成功: {}，耗时: {}ms", jobName, costTime);

            return ReturnT.SUCCESS;

        } catch (Exception e) {
            long costTime = System.currentTimeMillis() - startTime;
            XxlJobHelper.log("任务执行失败: {}，耗时: {}ms，错误: {}", jobName, costTime, e.getMessage());
            log.error("XXL-Job任务执行异常: {}", jobName, e);

            return new ReturnT<>(ReturnT.FAIL_CODE, "任务执行失败: " + e.getMessage());
        }
    }

    /**
     * 任务执行器接口
     */
    @FunctionalInterface
    public interface JobExecutor {
        void execute() throws Exception;
    }

    /**
     * 任务参数解析工具
     */
    public static class JobParamParser {

        /**
         * 解析整数参数
         */
        public static int parseInt(String param, int defaultValue) {
            try {
                return Integer.parseInt(param);
            } catch (NumberFormatException e) {
                XxlJobHelper.log("参数解析失败，使用默认值: {} -> {}", param, defaultValue);
                return defaultValue;
            }
        }

        /**
         * 解析长整数参数
         */
        public static long parseLong(String param, long defaultValue) {
            try {
                return Long.parseLong(param);
            } catch (NumberFormatException e) {
                XxlJobHelper.log("参数解析失败，使用默认值: {} -> {}", param, defaultValue);
                return defaultValue;
            }
        }

        /**
         * 解析布尔参数
         */
        public static boolean parseBoolean(String param, boolean defaultValue) {
            if ("true".equalsIgnoreCase(param)) {
                return true;
            } else if ("false".equalsIgnoreCase(param)) {
                return false;
            } else {
                XxlJobHelper.log("参数解析失败，使用默认值: {} -> {}", param, defaultValue);
                return defaultValue;
            }
        }
    }

    /**
     * 任务执行结果处理
     */
    public static class JobResultHandler {

        /**
         * 处理批量操作结果
         */
        public static void handleBatchResult(int successCount, int failCount, String operationName) {
            if (failCount == 0) {
                XxlJobHelper.log("{} 操作全部成功，成功数量: {}", operationName, successCount);
            } else {
                XxlJobHelper.log("{} 操作完成，成功: {}，失败: {}", operationName, successCount, failCount);
            }
        }

        /**
         * 处理分页批量操作
         */
        public static <T> void handlePagedBatchResult(int pageSize, int totalCount,
                                                      String operationName) {
            int totalPages = (int) Math.ceil((double) totalCount / pageSize);
            XxlJobHelper.log("{} 分页处理完成，总记录数: {}，页大小: {}，总页数: {}",
                    operationName, totalCount, pageSize, totalPages);
        }
    }

    /**
     * 任务执行时间统计
     */
    public static class JobTimeTracker {
        private final long startTime;
        private final String jobName;

        public JobTimeTracker(String jobName) {
            this.jobName = jobName;
            this.startTime = System.currentTimeMillis();
            XxlJobHelper.log("开始执行任务: {}", jobName);
        }

        public void logProgress(String message) {
            XxlJobHelper.log("[{}] {}", jobName, message);
        }

        public void complete() {
            long costTime = System.currentTimeMillis() - startTime;
            XxlJobHelper.log("任务执行完成: {}，总耗时: {}ms", jobName, costTime);
        }

        public void completeWithResult(String result) {
            long costTime = System.currentTimeMillis() - startTime;
            XxlJobHelper.log("任务执行完成: {}，结果: {}，总耗时: {}ms", jobName, result, costTime);
        }
    }
}