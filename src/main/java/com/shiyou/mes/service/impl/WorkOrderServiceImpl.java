package com.shiyou.mes.service.impl;

import com.shiyou.mes.common.ResultCode;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.dto.WorkOrderCreateRequest;
import com.shiyou.mes.entity.WorkOrder;
import com.shiyou.mes.exception.BusinessException;
import com.shiyou.mes.mapper.WorkOrderMapper;
import com.shiyou.mes.service.WorkOrderService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkOrderServiceImpl implements WorkOrderService {
    private final WorkOrderMapper workOrderMapper;

    public WorkOrderServiceImpl(WorkOrderMapper workOrderMapper) {
        this.workOrderMapper = workOrderMapper;
    }

    @Override
    public List<WorkOrder> list(PageQuery query, Integer status) {
        return workOrderMapper.list(query.getKeyword(), status, query.offset(), query.limit());
    }

    @Override
    public WorkOrder getById(Long id) {
        return workOrderMapper.getById(id);
    }

    @Override
    public boolean create(WorkOrderCreateRequest request) {
        if (request.getOrderNo() == null || request.getOrderNo().isBlank() || request.getPlanNum() == null || request.getPlanNum() <= 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }
        WorkOrder workOrder = new WorkOrder();
        workOrder.setOrderNo(request.getOrderNo());
        workOrder.setProductModel(request.getProductModel());
        workOrder.setPlanNum(request.getPlanNum());
        workOrder.setRemark(request.getRemark());
        return workOrderMapper.insert(workOrder) > 0;
    }

    @Override
    public boolean update(WorkOrder workOrder) {
        return workOrderMapper.update(workOrder) > 0;
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        if (workOrderMapper.getById(id) == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return workOrderMapper.updateStatus(id, status) > 0;
    }

    @Override
    public boolean delete(Long id) {
        return workOrderMapper.delete(id) > 0;
    }
}