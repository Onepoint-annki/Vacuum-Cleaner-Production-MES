package com.shiyou.mes.service.impl;

import com.shiyou.mes.common.ResultCode;
import com.shiyou.mes.dto.ExceptionHandleRequest;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.dto.ProductionExceptionRequest;
import com.shiyou.mes.entity.ProductionException;
import com.shiyou.mes.entity.WorkOrder;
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
    public ProductionException getById(Long id) {
        ProductionException item = mapper.getById(id);
        if (item == null) throw new BusinessException(ResultCode.NOT_FOUND, "异常记录不存在");
        return item;
    }

    @Override
    public List<WorkOrder> listReportableWorkOrders() {
        return mapper.listReportableWorkOrders();
    }

    @Override
    public List<String> listProductSnOptions(Long workOrderId) {
        if (workOrderId == null) return List.of();
        return mapper.listProductSnOptions(workOrderId);
    }
    @Override
    public boolean report(ProductionExceptionRequest rb, HttpServletRequest request) {
        if (rb == null) throw new BusinessException(ResultCode.PARAM_ERROR, "异常上报信息不能为空");
        if (isBlank(rb.getExceptionType())) throw new BusinessException(ResultCode.PARAM_ERROR, "异常类型不能为空");
        if (isBlank(rb.getExceptionDesc())) throw new BusinessException(ResultCode.PARAM_ERROR, "异常描述不能为空");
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
    public boolean update(ProductionExceptionRequest rb) {
        if (rb == null || rb.getId() == null) throw new BusinessException(ResultCode.PARAM_ERROR, "异常记录ID不能为空");
        ProductionException old = mapper.getById(rb.getId());
        if (old == null) throw new BusinessException(ResultCode.NOT_FOUND, "异常记录不存在");
        if (isBlank(rb.getExceptionType())) throw new BusinessException(ResultCode.PARAM_ERROR, "异常类型不能为空");
        if (isBlank(rb.getExceptionDesc())) throw new BusinessException(ResultCode.PARAM_ERROR, "异常描述不能为空");
        ProductionException item = new ProductionException();
        item.setId(rb.getId());
        item.setProductSn(trim(rb.getProductSn()));
        item.setWorkOrderId(rb.getWorkOrderId());
        item.setExceptionType(trim(rb.getExceptionType()));
        item.setExceptionDesc(trim(rb.getExceptionDesc()));
        item.setDescription(trim(rb.getExceptionDesc()));
        return mapper.updateInfo(item) > 0;
    }

    @Override
    public boolean delete(Long id) {
        if (id == null) throw new BusinessException(ResultCode.PARAM_ERROR, "异常记录ID不能为空");
        if (mapper.delete(id) <= 0) throw new BusinessException(ResultCode.NOT_FOUND, "异常记录不存在");
        return true;
    }

    @Override
    public boolean handle(ExceptionHandleRequest rb, HttpServletRequest request) {
        if (rb == null || rb.getId() == null) throw new BusinessException(ResultCode.PARAM_ERROR, "异常记录ID不能为空");
        ProductionException old = mapper.getById(rb.getId());
        if (old == null) throw new BusinessException(ResultCode.NOT_FOUND, "异常记录不存在");
        int oldStatus = old.getStatus() == null ? 0 : old.getStatus();
        int newStatus = rb.getStatus() == null ? oldStatus + 1 : rb.getStatus();
        if (newStatus < 1 || newStatus > 2) throw new BusinessException(ResultCode.PARAM_ERROR, "处理状态不正确");
        if (oldStatus >= 2) throw new BusinessException(ResultCode.BUSINESS_ERROR, "已处理的异常不能继续流转");
        if (newStatus != oldStatus + 1) throw new BusinessException(ResultCode.BUSINESS_ERROR, "异常状态只能按待处理、处理中、已处理的顺序流转");
        if (newStatus == 2 && isBlank(rb.getHandleResult())) throw new BusinessException(ResultCode.PARAM_ERROR, "处理结果不能为空");
        ProductionException item = new ProductionException();
        item.setId(rb.getId());
        item.setStatus(newStatus);
        item.setHandleResult(trim(rb.getHandleResult()));
        item.setHandlerId(RoleContext.getEmployeeId(request));
        return mapper.handle(item) > 0;
    }
    private boolean isBlank(String s){ return s == null || s.trim().isEmpty(); }
    private String trim(String s){ return s == null ? null : s.trim(); }
}
