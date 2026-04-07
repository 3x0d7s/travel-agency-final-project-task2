package com.epam.finaltask.exceptionHandler;

import com.epam.finaltask.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.context.MessageSource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    @Test
    void handleBadRequest_Returns400ViewAndLocalizedText() {
        MessageSource messageSource = mock(MessageSource.class);
        when(messageSource.getMessage(eq("error.400.title"), any(), eq(Locale.ENGLISH))).thenReturn("Bad request");
        when(messageSource.getMessage(eq("error.400.message"), any(), eq(Locale.ENGLISH))).thenReturn("Invalid input");
        GlobalExceptionHandler handler = new GlobalExceptionHandler(messageSource);
        Model model = new ExtendedModelMap();

        String view = handler.handleBadRequest(new IllegalArgumentException("bad"), model, Locale.ENGLISH);

        assertEquals("error/400", view);
        assertEquals("Bad request", model.getAttribute("errorTitle"));
        assertEquals("Invalid input", model.getAttribute("errorMessage"));
    }

    @Test
    void handleAccessDenied_Returns403View() {
        MessageSource messageSource = mock(MessageSource.class);
        when(messageSource.getMessage(eq("error.403.title"), any(), eq(Locale.ENGLISH))).thenReturn("Forbidden");
        when(messageSource.getMessage(eq("error.403.message"), any(), eq(Locale.ENGLISH))).thenReturn("Access denied");
        GlobalExceptionHandler handler = new GlobalExceptionHandler(messageSource);
        Model model = new ExtendedModelMap();

        String view = handler.handleAccessDenied(new AccessDeniedException("nope"), model, Locale.ENGLISH);

        assertEquals("error/403", view);
        assertEquals("Forbidden", model.getAttribute("errorTitle"));
        assertEquals("Access denied", model.getAttribute("errorMessage"));
    }

    @Test
    void handleNotFound_Returns404View() {
        MessageSource messageSource = mock(MessageSource.class);
        when(messageSource.getMessage(eq("error.404.title"), any(), eq(Locale.ENGLISH))).thenReturn("Not found");
        when(messageSource.getMessage(eq("error.404.message"), any(), eq(Locale.ENGLISH))).thenReturn("Page not found");
        GlobalExceptionHandler handler = new GlobalExceptionHandler(messageSource);
        Model model = new ExtendedModelMap();

        String view = handler.handleNotFound(new NoHandlerFoundException("GET", "/missing", null), model, Locale.ENGLISH);

        assertEquals("error/404", view);
        assertEquals("Not found", model.getAttribute("errorTitle"));
        assertEquals("Page not found", model.getAttribute("errorMessage"));
    }

    @Test
    void handleUnexpected_Returns500View() {
        MessageSource messageSource = mock(MessageSource.class);
        when(messageSource.getMessage(eq("error.500.title"), any(), eq(Locale.ENGLISH))).thenReturn("Error");
        when(messageSource.getMessage(eq("error.500.message"), any(), eq(Locale.ENGLISH))).thenReturn("Unexpected error");
        GlobalExceptionHandler handler = new GlobalExceptionHandler(messageSource);
        Model model = new ExtendedModelMap();

        String view = handler.handleUnexpected(new RuntimeException("boom"), model, Locale.ENGLISH);

        assertEquals("error/500", view);
        assertEquals("Error", model.getAttribute("errorTitle"));
        assertEquals("Unexpected error", model.getAttribute("errorMessage"));
    }
}
