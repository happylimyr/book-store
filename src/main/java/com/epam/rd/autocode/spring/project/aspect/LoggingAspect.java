package com.epam.rd.autocode.spring.project.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Slf4j
@Component
public class LoggingAspect {
    @Around("execution(* com.epam.rd.autocode.spring.project..service..*(..))")
    public Object logServiceMethods(ProceedingJoinPoint joinPoint) throws Throwable {

        String methodName = joinPoint.getSignature().toShortString();

        log.info("___Calling method: {}", methodName);

        try {
            Object result = joinPoint.proceed();

            log.info("___Method {} successful", methodName);
            return result;

        } catch (Exception e) {
            log.error("___Error in method {}: {}", methodName, e.getMessage(), e);
            throw e;
        }
    }
}
