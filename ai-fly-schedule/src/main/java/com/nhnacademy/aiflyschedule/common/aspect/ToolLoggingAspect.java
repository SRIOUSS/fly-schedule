package com.nhnacademy.aiflyschedule.common.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Slf4j
@Aspect
@Order(2)
@Component
public class ToolLoggingAspect {

    @Around("com.nhnacademy.aiflyschedule.common.aspect.CommonPointcut.toolPointcut()")
    public Object toolCallingLogs(ProceedingJoinPoint joinPoint) throws Throwable {
        String toolName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        log.info("========================================");
        log.info("Tool 호출 시작");
        log.info("Tool 이름: {}", toolName);
        log.info("파라미터: {}", Arrays.toString(args));
        log.info("========================================");

        Object result = joinPoint.proceed();

        log.info("========================================");
        log.info("Tool 호출 완료");
        log.info("Tool 이름: {}", toolName);
        log.info("결과 타입: {}", result != null ? result.getClass().getSimpleName() : "null");

        if (result != null) {
            String resultStr = result.toString();
            if (resultStr.length() > 500) {
                log.info("결과 (요약): {}... (총 {}글자)", resultStr.substring(0, 500), resultStr.length());
            } else {
                log.info("결과: {}", resultStr);
            }
        }
        log.info("========================================");

        return result;
    }
}
