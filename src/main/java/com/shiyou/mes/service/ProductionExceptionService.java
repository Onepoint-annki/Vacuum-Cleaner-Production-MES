package com.shiyou.mes.service;

import com.shiyou.mes.dto.ExceptionHandleRequest;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.dto.ProductionExceptionRequest;
import com.shiyou.mes.entity.ProductionException;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

public interface ProductionExceptionService {
    List<ProductionException> list(PageQuery query, Integer status, HttpServletRequest request);
    boolean report(ProductionExceptionRequest requestBody, HttpServletRequest request);
    boolean handle(ExceptionHandleRequest requestBody, HttpServletRequest request);
}
