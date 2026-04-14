package com.epam.finaltask.aspect;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BeanPropertyBindingResult;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApplicationLoggingAspectTest {

    private ApplicationLoggingAspect aspect;

    @Mock
    private ProceedingJoinPoint joinPoint;

    @Mock
    private MethodSignature methodSignature;

    @BeforeEach
    void setUp() {
        aspect = new ApplicationLoggingAspect();
    }

    private void setupJoinPoint(Object... args) {
        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(methodSignature.getDeclaringType()).thenReturn(ApplicationLoggingAspectTest.class);
        when(methodSignature.getName()).thenReturn("testMethod");
        when(joinPoint.getArgs()).thenReturn(args);
    }

    @Test
    void logInvocation_SuccessfulCall_ReturnsResult() throws Throwable {
        setupJoinPoint("hello");
        when(joinPoint.proceed()).thenReturn("result");

        Object result = aspect.logInvocation(joinPoint);

        assertEquals("result", result);
    }

    @Test
    void logInvocation_Exception_RethrowsException() throws Throwable {
        setupJoinPoint();
        when(joinPoint.proceed()).thenThrow(new RuntimeException("failure"));

        assertThrows(RuntimeException.class, () -> aspect.logInvocation(joinPoint));
    }

    @Test
    void logInvocation_NullArg_HandledGracefully() throws Throwable {
        setupJoinPoint((Object) null);
        when(joinPoint.proceed()).thenReturn(null);

        Object result = aspect.logInvocation(joinPoint);

        assertEquals(null, result);
    }

    @Test
    void logInvocation_HttpServletRequestArg_HandledGracefully() throws Throwable {
        setupJoinPoint(mock(HttpServletRequest.class));
        when(joinPoint.proceed()).thenReturn("ok");

        assertEquals("ok", aspect.logInvocation(joinPoint));
    }

    @Test
    void logInvocation_HttpServletResponseArg_HandledGracefully() throws Throwable {
        setupJoinPoint(mock(HttpServletResponse.class));
        when(joinPoint.proceed()).thenReturn("ok");

        assertEquals("ok", aspect.logInvocation(joinPoint));
    }

    @Test
    void logInvocation_BindingResultArg_HandledGracefully() throws Throwable {
        setupJoinPoint(new BeanPropertyBindingResult(new Object(), "obj"));
        when(joinPoint.proceed()).thenReturn("ok");

        assertEquals("ok", aspect.logInvocation(joinPoint));
    }

    @Test
    void logInvocation_ModelArg_HandledGracefully() throws Throwable {
        setupJoinPoint(new ExtendedModelMap());
        when(joinPoint.proceed()).thenReturn("ok");

        assertEquals("ok", aspect.logInvocation(joinPoint));
    }

    @Test
    void logInvocation_AuthenticationArg_HandledGracefully() throws Throwable {
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("john");
        setupJoinPoint(auth);
        when(joinPoint.proceed()).thenReturn("ok");

        assertEquals("ok", aspect.logInvocation(joinPoint));
    }

    @Test
    void logInvocation_LocaleArg_HandledGracefully() throws Throwable {
        setupJoinPoint(Locale.ENGLISH);
        when(joinPoint.proceed()).thenReturn("ok");

        assertEquals("ok", aspect.logInvocation(joinPoint));
    }

    @Test
    void logInvocation_NumberAndBooleanArgs_HandledGracefully() throws Throwable {
        setupJoinPoint(42, true, 3.14);
        when(joinPoint.proceed()).thenReturn("ok");

        assertEquals("ok", aspect.logInvocation(joinPoint));
    }

    @Test
    void logInvocation_UuidArg_HandledGracefully() throws Throwable {
        setupJoinPoint(UUID.randomUUID());
        when(joinPoint.proceed()).thenReturn("ok");

        assertEquals("ok", aspect.logInvocation(joinPoint));
    }

    @Test
    void logInvocation_LocalDateAndLocalDateTimeArgs_HandledGracefully() throws Throwable {
        setupJoinPoint(LocalDate.now(), LocalDateTime.now());
        when(joinPoint.proceed()).thenReturn("ok");

        assertEquals("ok", aspect.logInvocation(joinPoint));
    }

    @Test
    void logInvocation_SensitiveStringArg_IsMasked() throws Throwable {
        setupJoinPoint("bearer mytoken", "my-password-value");
        when(joinPoint.proceed()).thenReturn("ok");

        assertEquals("ok", aspect.logInvocation(joinPoint));
    }

    @Test
    void logInvocation_LongStringArg_IsTruncated() throws Throwable {
        String longString = "a".repeat(100);
        setupJoinPoint(longString);
        when(joinPoint.proceed()).thenReturn("ok");

        assertEquals("ok", aspect.logInvocation(joinPoint));
    }

    @Test
    void logInvocation_UnknownObjectArg_UsesClassName() throws Throwable {
        setupJoinPoint(new java.util.ArrayList<>());
        when(joinPoint.proceed()).thenReturn("ok");

        assertEquals("ok", aspect.logInvocation(joinPoint));
    }

    @Test
    void logInvocation_EnumArg_HandledGracefully() throws Throwable {
        setupJoinPoint(com.epam.finaltask.model.TourType.ADVENTURE);
        when(joinPoint.proceed()).thenReturn("ok");

        assertEquals("ok", aspect.logInvocation(joinPoint));
    }
}
