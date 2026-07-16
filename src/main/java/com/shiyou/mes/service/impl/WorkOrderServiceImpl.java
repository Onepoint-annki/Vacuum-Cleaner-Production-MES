package com.shiyou.mes.service.impl;

import com.shiyou.mes.common.ResultCode;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.dto.WorkOrderCreateRequest;
import com.shiyou.mes.entity.WorkOrder;
import com.shiyou.mes.exception.BusinessException;
import com.shiyou.mes.mapper.WorkOrderMapper;
import com.shiyou.mes.service.WorkOrderService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkOrderServiceImpl implements WorkOrderService {
    private static final int MAX_PLAN_NUM = 1_000_000;
    private final WorkOrderMapper workOrderMapper;

    public WorkOrderServiceImpl(WorkOrderMapper workOrderMapper) { this.workOrderMapper = workOrderMapper; }

    @Override
    public List<WorkOrder> list(PageQuery query, Integer status) { return workOrderMapper.list(query.safeKeyword(), query.safeQueryField(), status, query.offset(), query.limit()); }

    @Override
    public WorkOrder getById(Long id) {
        WorkOrder workOrder = workOrderMapper.getById(id);
        if (workOrder == null) throw new BusinessException(ResultCode.NOT_FOUND, "工单不存在");
        return workOrder;
    }

    @Override
    public boolean create(WorkOrderCreateRequest request) {
        validateCreate(request);
        WorkOrder workOrder = new WorkOrder();
        workOrder.setOrderNo(request.getOrderNo().trim());
        workOrder.setProductModel(request.getProductModel());
        workOrder.setPlanNum(request.getPlanNum());
        workOrder.setRemark(request.getRemark());
        try { return workOrderMapper.insert(workOrder) > 0; }
        catch (DuplicateKeyException e) { throw new BusinessException(ResultCode.BUSINESS_ERROR, "工单编号已重复"); }
    }

    @Override
    public boolean update(WorkOrder workOrder) {
        if (workOrder == null || workOrder.getId() == null) throw new BusinessException(ResultCode.PARAM_ERROR, "工单编号不能为空");
        WorkOrder old = workOrderMapper.getById(workOrder.getId());
        if (old == null) throw new BusinessException(ResultCode.NOT_FOUND, "工单不存在");
        if (isBlank(workOrder.getOrderNo())) workOrder.setOrderNo(old.getOrderNo());
        if (workOrder.getPlanNum() == null || workOrder.getPlanNum() <= 0 || workOrder.getPlanNum() > MAX_PLAN_NUM) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "计划数量必须在1到" + MAX_PLAN_NUM + "之间");
        }
        if (old.getFinishNum() != null && workOrder.getPlanNum() < old.getFinishNum()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "计划数量不能小于已完成数量");
        }
        try { return workOrderMapper.update(workOrder) > 0; }
        catch (DuplicateKeyException e) { throw new BusinessException(ResultCode.BUSINESS_ERROR, "工单编号已重复"); }
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        WorkOrder workOrder = workOrderMapper.getById(id);
        if (workOrder == null) throw new BusinessException(ResultCode.NOT_FOUND, "工单不存在");
        if (status == null || status < 0 || status > 3) throw new BusinessException(ResultCode.PARAM_ERROR, "工单状态不正确");
        if (status == 2) {
            int finishNum = workOrder.getFinishNum() == null ? 0 : workOrder.getFinishNum();
            int planNum = workOrder.getPlanNum() == null ? 0 : workOrder.getPlanNum();
            if (finishNum < planNum) throw new BusinessException(ResultCode.BUSINESS_ERROR, "生产数量未全部完成，不能标记为完工");
        }
        return workOrderMapper.updateStatus(id, status) > 0;
    }

    @Override
    public boolean delete(Long id) {
        if (workOrderMapper.delete(id) <= 0) throw new BusinessException(ResultCode.NOT_FOUND, "工单不存在");
        return true;
    }

    private void validateCreate(WorkOrderCreateRequest request) {
        if (request == null) throw new BusinessException(ResultCode.PARAM_ERROR, "工单信息不能为空");
        if (isBlank(request.getOrderNo())) throw new BusinessException(ResultCode.PARAM_ERROR, "工单编号不能为空");
        if (isBlank(request.getProductModel())) throw new BusinessException(ResultCode.PARAM_ERROR, "产品型号不能为空");
        if (request.getPlanNum() == null || request.getPlanNum() <= 0 || request.getPlanNum() > MAX_PLAN_NUM) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "计划数量必须在1到" + MAX_PLAN_NUM + "之间");
        }
    }
    private boolean isBlank(String v) { return v == null || v.trim().isEmpty(); }
}
