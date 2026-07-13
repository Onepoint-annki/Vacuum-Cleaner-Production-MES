package com.shiyou.mes.common;

import com.shiyou.mes.exception.BusinessException;
import com.shiyou.mes.exception.JwtException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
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
        return ResultData.fail(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public ResultData handleDuplicateKeyException(DuplicateKeyException e) {
        String detail = e.getMostSpecificCause() == null ? e.getMessage() : e.getMostSpecificCause().getMessage();
        String msg = duplicateMessage(detail);
        log.warn("duplicate key: {}", detail);
        return ResultData.fail(ResultCode.BUSINESS_ERROR.getCode(), msg);
    }

    @ExceptionHandler(JwtException.class)
    public ResultData handleJwtException(JwtException e) {
        log.warn("jwt exception: {}", e.getMessage());
        return ResultData.fail(ResultCode.TOKEN_ERROR.getCode(), ResultCode.TOKEN_ERROR.getMessage());
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public ResultData handleValidationException(Exception e) {
        String errorMsg;
        if (e instanceof MethodArgumentNotValidException ex) {
            errorMsg = ex.getBindingResult().getFieldErrors().stream().map(FieldError::getDefaultMessage).collect(Collectors.joining("；"));
        } else {
            BindException ex = (BindException) e;
            errorMsg = ex.getFieldErrors().stream().map(FieldError::getDefaultMessage).collect(Collectors.joining("；"));
        }
        if (errorMsg == null || errorMsg.isBlank()) {
            errorMsg = "参数校验失败，请检查输入内容";
        }
        log.warn("validation exception: {}", errorMsg);
        return ResultData.fail(ResultCode.PARAM_ERROR.getCode(), errorMsg);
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
        return ResultData.fail(ResultCode.FAILED.getCode(), "操作失败：" + safeMessage(e));
    }

    private String duplicateMessage(String detail) {
        String text = detail == null ? "" : detail.toLowerCase();
        if (text.contains("emp_no") || text.contains("employee_no")) return "工号已重复";
        if (text.contains("equipment_code")) return "设备编码已重复";
        if (text.contains("material_code")) return "物料编码已重复";
        if (text.contains("process_code")) return "工序编码已重复";
        if (text.contains("order_no")) return "工单编号已重复";
        if (text.contains("quality") || text.contains("product_sn")) return "该产品已存在重复记录";
        return "编码或唯一字段已重复，请检查后重新提交";
    }

    private String safeMessage(Exception e) {
        String msg = e.getMessage();
        if (msg == null || msg.isBlank()) return "请查看后台日志";
        return msg.length() > 120 ? msg.substring(0, 120) : msg;
    }
}
