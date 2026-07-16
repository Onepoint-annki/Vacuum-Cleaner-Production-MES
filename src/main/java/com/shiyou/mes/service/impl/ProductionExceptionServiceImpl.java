package com.shiyou.mes.service.impl;

import com.shiyou.mes.common.ResultCode;
import com.shiyou.mes.dto.ExceptionHandleRequest;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.dto.ProductionExceptionRequest;
import com.shiyou.mes.entity.ProductionException;
import com.shiyou.mes.exception.BusinessException;
import com.shiyou.mes.mapper.ProductionExceptionMapper;
import com.shiyou.mes.security.RoleContext;
import com.shiyou.mes.security.RoleType;
import com.shiyou.mes.service.ProductionExceptionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ProductionExceptionServiceImpl implements ProductionExceptionService {
    private final ProductionExceptionMapper mapper;
    public ProductionExceptionServiceImpl(ProductionExceptionMapper mapper) { this.mapper = mapper; }

    @Override
    public List<ProductionException> list(PageQuery query, Integer status, HttpServletRequest request) {
        Long reporter = RoleContext.getRole(request) != null && RoleContext.getRole(request) == RoleType.OPERATOR ? RoleContext.getEmployeeId(request) : null;
        return mapper.list(query.safeKeyword(), reporter, status, query.offset(), query.limit());
    }

    @Override
    public boolean report(ProductionExceptionRequest rb, HttpServletRequest request) {
        if (rb == null) throw new BusinessException(ResultCode.PARAM_ERROR, "????????");
        if (isBlank(rb.getExceptionType())) throw new BusinessException(ResultCode.PARAM_ERROR, "????????");
        if (isBlank(rb.getExceptionDesc())) throw new BusinessException(ResultCode.PARAM_ERROR, "????????");
        ProductionException item = new ProductionException();
        item.setProductSn(trim(rb.getProductSn()));
        item.setWorkOrderId(rb.getWorkOrderId());
        item.setReportUserId(RoleContext.getEmployeeId(request));
        item.setReporterId(RoleContext.getEmployeeId(request));
        item.setSeverity(2);
        item.setExceptionType(trim(rb.getExceptionType()));
        item.setExceptionDesc(trim(rb.getExceptionDesc()));
        item.setDescription(trim(rb.getExceptionDesc()));
        return mapper.insert(item) > 0;
    }

    @Override
    public boolean handle(ExceptionHandleRequest rb, HttpServletRequest request) {
        if (rb == null || rb.getId() == null) throw new BusinessException(ResultCode.PARAM_ERROR, "异常记录编号不能为空");
        ProductionException old = mapper.getById(rb.getId());
        if (old == null) throw new BusinessException(ResultCode.NOT_FOUND, "?????????");
        int status = rb.getStatus() == null ? 1 : rb.getStatus();
        if (status < 0 || status > 2) throw new BusinessException(ResultCode.PARAM_ERROR, "???????");
        ProductionException item = new ProductionException();
        item.setId(rb.getId()); item.setStatus(status); item.setHandleResult(trim(rb.getHandleResult())); item.setHandlerId(RoleContext.getEmployeeId(request));
        return mapper.handle(item) > 0;
    }
    private boolean isBlank(String s){ return s == null || s.trim().isEmpty(); }
    private String trim(String s){ return s == null ? null : s.trim(); }
}
