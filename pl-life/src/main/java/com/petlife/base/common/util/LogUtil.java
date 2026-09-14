package com.petlife.base.common.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 日志工具类
 */
@Slf4j
@Component
public class LogUtil {
    
    /**
     * 记录方法执行时间
     */
    public static void logExecutionTime(String methodName, long startTime) {
        long executionTime = System.currentTimeMillis() - startTime;
        if (executionTime > 1000) {
            log.warn("方法 {} 执行耗时: {}ms", methodName, executionTime);
        } else {
            log.debug("方法 {} 执行耗时: {}ms", methodName, executionTime);
        }
    }
    
    /**
     * 记录业务操作日志
     */
    public static void logBusinessOperation(String operation, String operator, String details) {
        log.info("业务操作 - 操作类型: {}, 操作人: {}, 详情: {}", operation, operator, details);
    }
    
    /**
     * 记录异常日志
     */
    public static void logException(String methodName, Exception e) {
        log.error("方法 {} 执行异常: {}", methodName, e.getMessage(), e);
    }
    
    /**
     * 记录SQL执行日志
     */
    public static void logSqlExecution(String sql, Object params, long executionTime) {
        if (executionTime > 1000) {
            log.warn("SQL执行缓慢 - SQL: {}, 参数: {}, 耗时: {}ms", sql, params, executionTime);
        } else {
            log.debug("SQL执行 - SQL: {}, 参数: {}, 耗时: {}ms", sql, params, executionTime);
        }
    }
}
