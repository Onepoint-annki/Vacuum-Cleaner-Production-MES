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
    public WorkOrderServiceImpl(WorkOrderMapper workOrderMapper) { this.workOrderMapper = workOrderMapper; }
    @Override public List<WorkOrder> list(PageQuery query, Integer status) { return workOrderMapper.list(query.getKeyword(), query.getQueryField(), status, query.offset(), query.limit()); }
    @Override public WorkOrder getById(Long id) { return workOrderMapper.getById(id); }
    @Override public boolean create(WorkOrderCreateRequest r) { if (r == null || blank(r.getOrderNo())) throw new BusinessException(ResultCode.PARAM_ERROR, "工单编号不能为空"); if (blank(r.getProductModel())) throw new BusinessException(ResultCode.PARAM_ERROR, "产品型号不能为空"); if (r.getPlanNum() == null || r.getPlanNum() <= 0 || r.getPlanNum() > 1000000) throw new BusinessException(ResultCode.PARAM_ERROR, "计划数量必须在1到1000000之间"); WorkOrder w = new WorkOrder(); w.setOrderNo(r.getOrderNo()); w.setProductModel(r.getProductModel()); w.setPlanNum(r.getPlanNum()); w.setRemark(r.getRemark()); return workOrderMapper.insert(w) > 0; }
    @Override public boolean update(WorkOrder w) { if (w == null || w.getId() == null) throw new BusinessException(ResultCode.PARAM_ERROR, "工单ID不能为空"); WorkOrder old = workOrderMapper.getById(w.getId()); if (old == null) throw new BusinessException(ResultCode.NOT_FOUND, "工单不存在"); if (blank(w.getOrderNo())) w.setOrderNo(old.getOrderNo()); if (blank(w.getProductModel())) throw new BusinessException(ResultCode.PARAM_ERROR, "产品型号不能为空"); if (w.getPlanNum() == null || w.getPlanNum() <= 0 || w.getPlanNum() > 1000000) throw new BusinessException(ResultCode.PARAM_ERROR, "计划数量必须在1到1000000之间"); if (old.getFinishNum() != null && w.getPlanNum() < old.getFinishNum()) throw new BusinessException(ResultCode.PARAM_ERROR, "计划数量不能小于已完成数量"); return workOrderMapper.update(w) > 0; }
    @Override public boolean updateStatus(Long id, Integer status) { WorkOrder w = workOrderMapper.getById(id); if (w == null) throw new BusinessException(ResultCode.NOT_FOUND, "工单不存在"); if (status == null || status < 0 || status > 3) throw new BusinessException(ResultCode.PARAM_ERROR, "工单状态不正确"); if (status == 2 && (w.getFinishNum() == null || w.getPlanNum() == null || w.getFinishNum() < w.getPlanNum())) throw new BusinessException(ResultCode.BUSINESS_ERROR, "生产数量未全部完成，不能标记为完工"); return workOrderMapper.updateStatus(id, status) > 0; }
    @Override public boolean delete(Long id) { return workOrderMapper.delete(id) > 0; }
    private boolean blank(String s) { return s == null || s.trim().isEmpty(); }
}
