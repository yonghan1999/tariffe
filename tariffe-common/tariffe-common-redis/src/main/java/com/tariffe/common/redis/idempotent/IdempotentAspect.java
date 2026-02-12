package com.tariffe.common.redis.idempotent;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import com.tariffe.common.core.exception.BusinessException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Aspect for handling idempotency based on @Idempotent annotation.
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class IdempotentAspect {
    private final IdempotentService idempotentService;
    private final ExpressionParser expressionParser = new SpelExpressionParser();

    /**
     * Around advice for methods annotated with @Idempotent.
     *
     * @param joinPoint the proceeding join point
     * @param idempotent the idempotent annotation
     * @return the result of the method execution (cached or new)
     * @throws Throwable if duplicate request or method throws exception
     */
    @Around("@annotation(idempotent)")
    public Object enforceIdempotency(ProceedingJoinPoint joinPoint, Idempotent idempotent) throws Throwable {
        String methodName =
                ((MethodSignature) joinPoint.getSignature()).getMethod().getName();
        String keyExpression = idempotent.keyExpression();
        int expireSeconds = idempotent.expireSeconds();
        String message = idempotent.message();

        // Parse the key expression using SpEL
        String idempotentKey = parseKeyExpression(joinPoint, keyExpression);

        // Check if this is a duplicate request
        if (!idempotentService.setIfAbsent(idempotentKey, methodName, expireSeconds)) {
            log.warn("Duplicate request detected for method: {}, key: {}", methodName, idempotentKey);

            // Try to get cached result
            Object cachedResult = idempotentService.getResult(idempotentKey, Object.class);
            if (cachedResult != null) {
                log.debug("Returning cached result for idempotent key: {}", idempotentKey);
                return cachedResult;
            }

            throw new BusinessException("DUPLICATE_REQUEST", message);
        }

        // Execute the method and cache the result
        try {
            Object result = joinPoint.proceed();
            idempotentService.cacheResult(idempotentKey, result, expireSeconds);
            return result;
        } catch (Exception e) {
            // Remove the idempotent key if execution fails
            idempotentService.setIfAbsent(idempotentKey, methodName, 1);
            throw e;
        }
    }

    /**
     * Parse the key expression using SpEL.
     *
     * @param joinPoint the proceeding join point
     * @param expression the SpEL expression
     * @return the parsed key value
     */
    private String parseKeyExpression(ProceedingJoinPoint joinPoint, String expression) {
        try {
            EvaluationContext context = createEvaluationContext(joinPoint);
            return expressionParser.parseExpression(expression).getValue(context, String.class);
        } catch (Exception e) {
            log.error("Failed to parse idempotent key expression: {}", expression, e);
            throw new BusinessException("INVALID_IDEMPOTENT_KEY", "Failed to parse idempotent key expression");
        }
    }

    /**
     * Create evaluation context for SpEL parsing.
     *
     * @param joinPoint the proceeding join point
     * @return the evaluation context
     */
    private EvaluationContext createEvaluationContext(ProceedingJoinPoint joinPoint) {
        StandardEvaluationContext context = new StandardEvaluationContext();
        Object[] args = joinPoint.getArgs();
        String[] parameterNames = ((MethodSignature) joinPoint.getSignature()).getParameterNames();

        for (int i = 0; i < parameterNames.length && i < args.length; i++) {
            context.setVariable(parameterNames[i], args[i]);
        }

        return context;
    }
}
