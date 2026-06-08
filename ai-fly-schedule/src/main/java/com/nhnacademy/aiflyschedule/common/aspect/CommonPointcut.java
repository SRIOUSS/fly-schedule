package com.nhnacademy.aiflyschedule.common.aspect;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class CommonPointcut {

    @Pointcut("execution(* com.nhnacademy.aiflyschedule.common.tool..*(..))")
    public void toolPointcut() {}
}
