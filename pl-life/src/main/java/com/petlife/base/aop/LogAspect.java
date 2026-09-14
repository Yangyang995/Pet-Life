package com.petlife.base.aop;

import com.petlife.base.common.util.LogUtil;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

import java.lang.reflect.Method;

/**
 * 日志切面
 */
@Slf4j
@Aspect
@Component
public class LogAspect {

    @Pointcut("execution(* com.petlife.life..service.*(..))")
    public void servicePointcut() {}

    @Pointcut("execution(* com.petlife.life.front.module..controller.*.*(..))")
    public void frontControllerPointcut() {}
    
    @Pointcut("@annotation(com.petlife.base.aop.LogLevel)")
    public void logLevelAnnotatedMethod() {}
    
    @Pointcut("frontControllerPointcut() && @annotation(com.petlife.base.aop.LogLevel)")
    public void frontControllerWithLogLevelPointcut() {}

    @Before("frontControllerWithLogLevelPointcut()")
    public void beforeControllerWithLogLevel(JoinPoint joinPoint) {
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        LogLevel logLevel = method.getAnnotation(LogLevel.class);
        if (logLevel != null) {
            log.info("开始执行Controller方法: {}.{}", logLevel.value(), logLevel.desc());
        }
    }
    
    @Pointcut("frontControllerPointcut() && !logLevelAnnotatedMethod()")
    public void frontControllerWithoutLogLevelPointcut() {}

    @Around("frontControllerWithoutLogLevelPointcut()")
    public Object aroundController(ProceedingJoinPoint joinPoint) throws Throwable {
        // 获取方法名和类名
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();

        // 记录方法开始执行日志
        log.info("开始执行Controller方法: {}.{}", className, methodName);

        // 创建并启动计时器
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();

        try {
            // 执行目标方法
            Object result = joinPoint.proceed();
            stopWatch.stop();

            // 记录方法执行成功日志(包含耗时)
            log.info("Controller方法执行成功: {}.{}, 耗时: {}ms",
                    className, methodName, stopWatch.getTotalTimeMillis());
            return result;
        } catch (Exception e) {
            stopWatch.stop();
            // 记录异常日志
            LogUtil.logException(methodName, e);
            throw e;
        }
    }


    @Around("servicePointcut()")
    public Object aroundService(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();

        log.debug("开始执行Service方法: {}.{}", className, methodName);

        StopWatch stopWatch = new StopWatch();
        stopWatch.start();

        try {
            Object result = joinPoint.proceed();
            stopWatch.stop();

            log.debug("Service方法执行成功: {}.{}, 耗时: {}ms",
                    className, methodName, stopWatch.getTotalTimeMillis());
            return result;
        } catch (Exception e) {
            stopWatch.stop();
            LogUtil.logException(methodName, e);
            throw e;
        }
    }
}