package com.nhnacademy.aiflyschedule.common.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Order(4)
@Component
public class ToolFilteringAspect {

    @Around("com.nhnacademy.aiflyschedule.common.aspect.CommonPointcut.toolPointcut()")
    public Object filterToolFilter(ProceedingJoinPoint joinPoint) throws Throwable {
        Object result = joinPoint.proceed();

        if (result instanceof String resultStr && resultStr.length() > 500) {
            log.warn("결과가 너무 큽니다. 500자로 제한합니다.");
            return resultStr.substring(0, 500) + "...";
        }
        return result;
    }
}
