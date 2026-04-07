package com.epam.finaltask.aspect;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Collectors;

@Aspect
@Component
@Order(Ordered.LOWEST_PRECEDENCE - 100)
@ConditionalOnProperty(
        value = "application.logging.aop.enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class ApplicationLoggingAspect {
    private static final Logger logger = LoggerFactory.getLogger(ApplicationLoggingAspect.class);
    private static final long SLOW_CALL_THRESHOLD_MS = 500L;

    @Pointcut("execution(public * com.epam.finaltask.controller..*(..))")
    public void controllerLayer() {
    }

    @Pointcut("execution(public * com.epam.finaltask.service..*(..))")
    public void serviceLayer() {
    }

    @Around("controllerLayer() || serviceLayer()")
    public Object logInvocation(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String method = signature.getDeclaringType().getSimpleName() + "." + signature.getName();
        String args = Arrays.stream(joinPoint.getArgs())
                .map(this::safeValue)
                .collect(Collectors.joining(", "));

        long startedAt = System.nanoTime();
        try {
            Object result = joinPoint.proceed();
            long elapsedMs = elapsedMs(startedAt);
            if (elapsedMs > SLOW_CALL_THRESHOLD_MS) {
                logger.warn("SLOW call {}({}) finished in {} ms -> {}", method, args, elapsedMs, safeValue(result));
            } else {
                logger.debug("Call {}({}) finished in {} ms -> {}", method, args, elapsedMs, safeValue(result));
            }
            return result;
        } catch (Exception ex) {
            long elapsedMs = elapsedMs(startedAt);
            logger.error("Failed call {}({}) after {} ms: {}", method, args, elapsedMs, ex.getMessage(), ex);
            throw ex;
        }
    }

    private long elapsedMs(long startedAt) {
        return (System.nanoTime() - startedAt) / 1_000_000;
    }

    private String safeValue(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof HttpServletRequest) {
            return "HttpServletRequest";
        }
        if (value instanceof HttpServletResponse) {
            return "HttpServletResponse";
        }
        if (value instanceof BindingResult bindingResult) {
            return "BindingResult(errors=" + bindingResult.getErrorCount() + ")";
        }
        if (value instanceof Model) {
            return "Model";
        }
        if (value instanceof Authentication authentication) {
            return "Authentication(name=" + maskIfSensitive(authentication.getName()) + ")";
        }
        if (value instanceof Locale locale) {
            return "Locale(" + locale + ")";
        }
        if (value instanceof String text) {
            return "\"" + maskIfSensitive(text) + "\"";
        }
        if (value instanceof Number
                || value instanceof Boolean
                || value instanceof Enum<?>
                || value instanceof UUID
                || value instanceof LocalDate
                || value instanceof LocalDateTime) {
            return String.valueOf(value);
        }
        if (isSensitiveType(value.getClass().getSimpleName())) {
            return value.getClass().getSimpleName() + "(masked)";
        }
        return value.getClass().getSimpleName();
    }

    private String maskIfSensitive(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        String lower = value.toLowerCase();
        if (lower.contains("bearer ")
                || lower.contains("password")
                || lower.contains("secret")
                || lower.contains("token")
                || lower.contains("cookie")) {
            return "***";
        }
        return value.length() > 80 ? value.substring(0, 80) + "..." : value;
    }

    private boolean isSensitiveType(String simpleName) {
        String lower = simpleName.toLowerCase();
        return lower.contains("password")
                || lower.contains("token")
                || lower.contains("secret")
                || lower.contains("credential")
                || lower.contains("jwt");
    }
}
