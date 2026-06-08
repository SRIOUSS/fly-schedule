package com.nhnacademy.aiflyschedule.common.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Order(1)
@Component
public class ToolErrorHandlingAspect {

    @Around("com.nhnacademy.aiflyschedule.common.aspect.CommonPointcut.toolPointcut()")
    public Object handleToolError(ProceedingJoinPoint joinPoint) throws Throwable {
        String toolName = joinPoint.getSignature().getName();
        try {
            return joinPoint.proceed();
        } catch (Exception e) {
            log.error("Tool 실행 실패: {}", toolName);
            return "항공편 검색 중 오류가 발생했습니다: %s".formatted(e.getMessage());
        }
    }
}
