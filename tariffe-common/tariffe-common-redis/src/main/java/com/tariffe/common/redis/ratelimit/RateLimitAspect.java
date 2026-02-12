package com.tariffe.common.redis.ratelimit;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import com.tariffe.common.core.exception.BusinessException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Aspect for handling rate limiting based on @RateLimit annotation.
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class RateLimitAspect {
    private final RateLimiter rateLimiter;

    /**
     * Around advice for methods annotated with @RateLimit.
     *
     * @param joinPoint the proceeding join point
     * @param rateLimit the rate limit annotation
     * @return the result of the method execution
     * @throws Throwable if rate limit exceeded or method throws exception
     */
    @Around("@annotation(rateLimit)")
    public Object enforceRateLimit(ProceedingJoinPoint joinPoint, RateLimit rateLimit) throws Throwable {
        String key = rateLimit.key();
        int maxTokens = rateLimit.maxTokens();
        int expireSeconds = rateLimit.expireSeconds();

        if (!rateLimiter.tryAcquire(key, maxTokens, expireSeconds)) {
            String methodName =
                    ((MethodSignature) joinPoint.getSignature()).getMethod().getName();
            log.warn("Rate limit exceeded for method: {}, key: {}", methodName, key);
            throw new BusinessException("RATE_LIMIT_EXCEEDED", "Rate limit exceeded. Please try again later.");
        }

        return joinPoint.proceed();
    }
}
