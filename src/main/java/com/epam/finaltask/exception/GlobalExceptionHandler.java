package com.epam.finaltask.exception;

import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@ControllerAdvice(basePackages = "com.epam.finaltask.controller")
public class GlobalExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final MessageSource messageSource;

    public GlobalExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @ExceptionHandler({
            IllegalArgumentException.class,
            IllegalStateException.class,
            MethodArgumentTypeMismatchException.class,
            MethodArgumentNotValidException.class
    })
    public String handleBadRequest(Exception ex, Model model, Locale locale) {
        logger.debug("Handling bad request for MVC flow", ex);
        return renderError(model, locale, "error.400.title", "error.400.message", "error/400");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public String handleAccessDenied(AccessDeniedException ex, Model model, Locale locale) {
        logger.debug("Handling access denied for MVC flow", ex);
        return renderError(model, locale, "error.403.title", "error.403.message", "error/403");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public String handel(AccessDeniedException ex, Model model, Locale locale) {
        logger.debug("Handling access denied for MVC flow", ex);
        return renderError(model, locale, "error.403.title", "error.403.message", "error/403");
    }

    @ExceptionHandler({
            NoHandlerFoundException.class,
            NoResourceFoundException.class
    })
    public String handleNotFound(Exception ex, Model model, Locale locale) {
        logger.debug("Handling not found for MVC flow", ex);
        return renderError(model, locale, "error.404.title", "error.404.message", "error/404");
    }

    @ExceptionHandler(Exception.class)
    public String handleUnexpected(Exception ex, Model model, Locale locale) {
        logger.error("Unexpected MVC error", ex);
        return renderError(model, locale, "error.500.title", "error.500.message", "error/500");
    }

    private String renderError(
            Model model,
            Locale locale,
            String titleKey,
            String messageKey,
            String viewName
    ) {
        model.addAttribute("errorTitle", messageSource.getMessage(titleKey, null, locale));
        model.addAttribute("errorMessage", messageSource.getMessage(messageKey, null, locale));
        return viewName;
    }
}
