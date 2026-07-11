package com.shiyou.mes.service;

import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.dto.WorkOrderCreateRequest;
import com.shiyou.mes.entity.WorkOrder;

import java.util.List;

public interface WorkOrderService {
    List<WorkOrder> list(PageQuery query, Integer status);

    WorkOrder getById(Long id);

    boolean create(WorkOrderCreateRequest request);

    boolean update(WorkOrder workOrder);

    boolean updateStatus(Long id, Integer status);

    boolean delete(Long id);
}