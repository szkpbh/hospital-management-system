package com.example.hms;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect @Component
public class LoggingAspect {
    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    // Logs method names and timing only, never arguments (they hold patient data)
    @Around("execution(public * com.example.hms.*Service.*(..))")
    public Object timed(ProceedingJoinPoint call) throws Throwable {
        long start = System.nanoTime();
        String result = "failed";
        try {
            Object value = call.proceed();
            result = "ok";
            return value;
        } finally {
            log.info("{} {} in {} ms", call.getSignature().toShortString(), result,
                    (System.nanoTime() - start) / 1_000_000);
        }
    }
}
