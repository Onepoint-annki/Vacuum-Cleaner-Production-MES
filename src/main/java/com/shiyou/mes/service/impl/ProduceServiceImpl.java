package com.shiyou.mes.service.impl;

import com.shiyou.mes.common.ResultCode;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.dto.ProduceFinishRequest;
import com.shiyou.mes.dto.ProduceStartRequest;
import com.shiyou.mes.entity.ProduceRecord;
import com.shiyou.mes.entity.WorkOrder;
import com.shiyou.mes.exception.BusinessException;
import com.shiyou.mes.mapper.ProduceRecordMapper;
import com.shiyou.mes.mapper.WorkOrderMapper;
import com.shiyou.mes.service.ProduceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProduceServiceImpl implements ProduceService {
    private final ProduceRecordMapper produceRecordMapper;
    private final WorkOrderMapper workOrderMapper;
    public ProduceServiceImpl(ProduceRecordMapper produceRecordMapper, WorkOrderMapper workOrderMapper) { this.produceRecordMapper = produceRecordMapper; this.workOrderMapper = workOrderMapper; }
    @Override public List<ProduceRecord> list(PageQuery query, Long workOrderId, Integer status) { return produceRecordMapper.list(query.getKeyword(), workOrderId, status, query.offset(), query.limit()); }
    @Override public ProduceRecord getById(Long id) { ProduceRecord r = produceRecordMapper.getById(id); if (r == null) throw new BusinessException(ResultCode.NOT_FOUND, "生产记录不存在"); return r; }
    @Override public List<ProduceRecord> pendingQuality(PageQuery query, Long workOrderId) { return produceRecordMapper.pendingQuality(workOrderId, query.offset(), query.limit()); }
    @Override public ProduceRecord start(ProduceStartRequest r) { if (r == null) throw new BusinessException(ResultCode.PARAM_ERROR, "生产报工信息不能为空"); if (blank(r.getProductSn())) throw new BusinessException(ResultCode.PARAM_ERROR, "产品SN不能为空"); if (r.getWorkOrderId() == null) throw new BusinessException(ResultCode.PARAM_ERROR, "请选择工单"); if (r.getProcessId() == null) throw new BusinessException(ResultCode.PARAM_ERROR, "请选择工序"); if (r.getEmployeeId() == null) throw new BusinessException(ResultCode.PARAM_ERROR, "请选择操作工"); WorkOrder w = workOrderMapper.getById(r.getWorkOrderId()); if (w == null) throw new BusinessException(ResultCode.NOT_FOUND, "工单不存在"); if (w.getStatus() != null && w.getStatus() >= 2) throw new BusinessException(ResultCode.BUSINESS_ERROR, "工单已完工或作废，不能继续报工"); ProduceRecord record = new ProduceRecord(); record.setProductSn(r.getProductSn()); record.setWorkOrderId(r.getWorkOrderId()); record.setProcessId(r.getProcessId()); record.setEmployeeId(r.getEmployeeId()); record.setEquipmentId(r.getEquipmentId()); produceRecordMapper.insert(record); if (w.getStatus() == null || w.getStatus() == 0) workOrderMapper.updateStatus(w.getId(), 1); return record; }
    @Override @Transactional(rollbackFor = Exception.class) public boolean finish(ProduceFinishRequest r) { if (r == null || r.getRecordId() == null) throw new BusinessException(ResultCode.PARAM_ERROR, "生产记录ID不能为空"); ProduceRecord record = produceRecordMapper.getById(r.getRecordId()); if (record == null) throw new BusinessException(ResultCode.NOT_FOUND, "生产记录不存在"); int updated = produceRecordMapper.finish(r.getRecordId(), r.getRemark()); if (updated <= 0) throw new BusinessException(ResultCode.BUSINESS_ERROR, "该生产记录不是生产中状态，不能重复结束"); workOrderMapper.increaseFinishNum(record.getWorkOrderId()); return true; }
    @Override public boolean update(ProduceRecord record) { if (record.getId() == null || produceRecordMapper.getById(record.getId()) == null) throw new BusinessException(ResultCode.NOT_FOUND, "生产记录不存在"); return produceRecordMapper.update(record) > 0; }
    @Override public boolean delete(Long id) { if (produceRecordMapper.delete(id) <= 0) throw new BusinessException(ResultCode.NOT_FOUND, "生产记录不存在"); return true; }
    private boolean blank(String s) { return s == null || s.trim().isEmpty(); }
}
