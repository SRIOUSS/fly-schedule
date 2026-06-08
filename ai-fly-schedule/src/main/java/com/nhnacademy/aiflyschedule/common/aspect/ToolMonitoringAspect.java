package com.nhnacademy.aiflyschedule.common.aspect;

import com.nhnacademy.aiflyschedule.common.monitor.PerformanceMonitor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

@Slf4j
@Aspect
@Component
@Order(3)
@RequiredArgsConstructor
public class ToolMonitoringAspect {

    private final PerformanceMonitor performanceMonitor;

    @Around("com.nhnacademy.aiflyschedule.common.aspect.CommonPointcut.toolPointcut()")
    public Object monitorToolPerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        String toolName = joinPoint.getSignature().getName();

        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        Object result = joinPoint.proceed();
        stopWatch.stop();

        long duration = stopWatch.getTotalTimeMillis();
        log.info("Tool 실행 시간: {} - {}ms", toolName, duration);

        performanceMonitor.recordToolCall(toolName, duration);

        return result;
    }
}
