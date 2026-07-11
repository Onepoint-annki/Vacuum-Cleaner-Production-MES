package com.shiyou.mes.common;

import com.shiyou.mes.exception.BusinessException;
import com.shiyou.mes.exception.JwtException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public ResultData handleBusinessException(BusinessException e) {
        log.info("business exception: {}", e.getMessage());
        return ResultData.fail(ResultCode.BUSINESS_ERROR, e.getMessage());
    }

    @ExceptionHandler(JwtException.class)
    public ResultData handleJwtException(JwtException e) {
        log.warn("jwt exception: {}", e.getMessage());
        return ResultData.fail(ResultCode.TOKEN_ERROR, e.getMessage());
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public ResultData handleValidationException(Exception e) {
        String errorMsg;
        if (e instanceof MethodArgumentNotValidException ex) {
            errorMsg = ex.getBindingResult().getFieldErrors().stream()
                    .map(FieldError::getDefaultMessage)
                    .collect(Collectors.joining("; "));
        } else {
            BindException ex = (BindException) e;
            errorMsg = ex.getFieldErrors().stream()
                    .map(FieldError::getDefaultMessage)
                    .collect(Collectors.joining("; "));
        }
        log.warn("validation exception: {}", errorMsg);
        return ResultData.fail(ResultCode.PARAM_ERROR, errorMsg);
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResultData handle404Exception(NoHandlerFoundException e) {
        log.warn("404 not found: {}", e.getRequestURL());
        return ResultData.fail(ResultCode.NOT_FOUND);
    }

    @ExceptionHandler(Exception.class)
    public ResultData handleSystemException(Exception e) {
        log.error("system exception", e);
        return ResultData.fail(ResultCode.FAILED);
    }
}
