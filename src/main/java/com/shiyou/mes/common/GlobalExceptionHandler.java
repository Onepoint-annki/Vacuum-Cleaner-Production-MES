package com.shiyou.mes.common;

import com.shiyou.mes.exception.BusinessException;
import com.shiyou.mes.exception.JwtException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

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

    @ExceptionHandler(DuplicateKeyException.class)
    public ResultData handleDuplicateKey(DuplicateKeyException e) {
        String msg = e.getMessage();
        if (msg != null) {
            if (msg.contains("uk_employee_no")) return ResultData.fail(ResultCode.BUSINESS_ERROR, "工号已重复");
            if (msg.contains("uk_equipment_code")) return ResultData.fail(ResultCode.BUSINESS_ERROR, "设备编码已重复");
            if (msg.contains("uk_material_code")) return ResultData.fail(ResultCode.BUSINESS_ERROR, "物料编码已重复");
            if (msg.contains("uk_process_code")) return ResultData.fail(ResultCode.BUSINESS_ERROR, "工序编码已重复");
            if (msg.contains("uk_work_order_no")) return ResultData.fail(ResultCode.BUSINESS_ERROR, "工单编号已重复");
            if (msg.contains("uk_quality_sn")) return ResultData.fail(ResultCode.BUSINESS_ERROR, "该产品已登记质检结果");
            if (msg.contains("uk_storage_sn")) return ResultData.fail(ResultCode.BUSINESS_ERROR, "该产品已入库");
        }
        return ResultData.fail(ResultCode.BUSINESS_ERROR, "编码或唯一字段已重复");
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
        return ResultData.fail(ResultCode.PARAM_ERROR, errorMsg.isBlank() ? "参数错误" : errorMsg);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResultData handleJsonException(HttpMessageNotReadableException e) {
        return ResultData.fail(ResultCode.PARAM_ERROR, "请求数据格式错误，请检查日期、数字等字段");
    }

    @ExceptionHandler(Exception.class)
    public ResultData handleSystemException(Exception e) {
        log.error("system exception", e);
        return ResultData.fail(ResultCode.FAILED, e.getMessage() == null ? ResultCode.FAILED.getMessage() : e.getMessage());
    }
}
