package com.shiyou.mes.service.impl;

import com.shiyou.mes.common.ResultCode;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.dto.ProduceFinishRequest;
import com.shiyou.mes.dto.ProduceStartRequest;
import com.shiyou.mes.entity.Employee;
import com.shiyou.mes.entity.ProduceRecord;
import com.shiyou.mes.entity.WorkOrder;
import com.shiyou.mes.exception.BusinessException;
import com.shiyou.mes.mapper.EmployeeMapper;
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
    private final EmployeeMapper employeeMapper;

    public ProduceServiceImpl(ProduceRecordMapper produceRecordMapper, WorkOrderMapper workOrderMapper, EmployeeMapper employeeMapper) {
        this.produceRecordMapper = produceRecordMapper;
        this.workOrderMapper = workOrderMapper;
        this.employeeMapper = employeeMapper;
    }

    @Override
    public List<ProduceRecord> list(PageQuery query, Long workOrderId, Integer status) {
        return produceRecordMapper.list(query.safeKeyword(), query.safeQueryField(), workOrderId, status, query.offset(), query.limit());
    }

    @Override
    public ProduceRecord getById(Long id) {
        ProduceRecord record = produceRecordMapper.getById(id);
        if (record == null) throw new BusinessException(ResultCode.NOT_FOUND, "生产记录不存在");
        return record;
    }

    @Override
    public List<ProduceRecord> pendingQuality(PageQuery query, Long workOrderId) {
        return produceRecordMapper.pendingQuality(query.safeKeyword(), query.safeQueryField(), workOrderId, query.offset(), query.limit());
    }

    @Override
    public ProduceRecord start(ProduceStartRequest request) {
        validateStart(request);
        WorkOrder workOrder = workOrderMapper.getById(request.getWorkOrderId());
        if (workOrder == null) throw new BusinessException(ResultCode.NOT_FOUND, "工单不存在");
        if (workOrder.getStatus() != null && workOrder.getStatus() >= 2) throw new BusinessException(ResultCode.BUSINESS_ERROR, "工单已完工或已取消，不能继续生产");
        int planNum = workOrder.getPlanNum() == null ? 0 : workOrder.getPlanNum();
        int finishNum = workOrder.getFinishNum() == null ? 0 : workOrder.getFinishNum();
        if (finishNum >= planNum) throw new BusinessException(ResultCode.BUSINESS_ERROR, "工单计划数量已全部生产完成，不能继续报工");
        Long employeeId = resolveEmployeeId(request);
        ProduceRecord record = new ProduceRecord();
        record.setProductSn(request.getProductSn().trim());
        record.setWorkOrderId(request.getWorkOrderId());
        record.setProcessId(request.getProcessId());
        record.setEmployeeId(employeeId);
        record.setEquipmentId(request.getEquipmentId());
        produceRecordMapper.insert(record);
        if (workOrder.getStatus() == null || workOrder.getStatus() == 0) workOrderMapper.updateStatus(workOrder.getId(), 1);
        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean finish(ProduceFinishRequest request) {
        if (request == null || request.getRecordId() == null) throw new BusinessException(ResultCode.PARAM_ERROR, "生产记录ID不能为空");
        ProduceRecord record = produceRecordMapper.getById(request.getRecordId());
        if (record == null) throw new BusinessException(ResultCode.NOT_FOUND, "生产记录不存在");
        if (record.getStatus() != null && record.getStatus() == 1) throw new BusinessException(ResultCode.BUSINESS_ERROR, "该生产记录已结束，不能重复完工");
        WorkOrder workOrder = workOrderMapper.getById(record.getWorkOrderId());
        if (workOrder == null) throw new BusinessException(ResultCode.NOT_FOUND, "关联工单不存在");
        int planNum = workOrder.getPlanNum() == null ? 0 : workOrder.getPlanNum();
        int finishNum = workOrder.getFinishNum() == null ? 0 : workOrder.getFinishNum();
        if (finishNum >= planNum) throw new BusinessException(ResultCode.BUSINESS_ERROR, "工单计划数量已全部生产完成，不能重复增加完成数量");
        int updated = produceRecordMapper.finish(request.getRecordId(), request.getRemark());
        if (updated <= 0) throw new BusinessException(ResultCode.BUSINESS_ERROR, "生产记录状态异常，结束生产失败");
        workOrderMapper.increaseFinishNum(record.getWorkOrderId());
        WorkOrder after = workOrderMapper.getById(record.getWorkOrderId());
        if (after != null && after.getFinishNum() != null && after.getPlanNum() != null && after.getFinishNum() >= after.getPlanNum()) {
            workOrderMapper.updateStatus(after.getId(), 2);
        }
        return true;
    }

    @Override
    public boolean update(ProduceRecord record) {
        if (record == null || record.getId() == null || produceRecordMapper.getById(record.getId()) == null) throw new BusinessException(ResultCode.NOT_FOUND, "生产记录不存在");
        if (isBlank(record.getProductSn())) throw new BusinessException(ResultCode.PARAM_ERROR, "产品SN不能为空");
        return produceRecordMapper.update(record) > 0;
    }

    @Override
    public boolean delete(Long id) {
        if (produceRecordMapper.delete(id) <= 0) throw new BusinessException(ResultCode.NOT_FOUND, "生产记录不存在");
        return true;
    }

    private void validateStart(ProduceStartRequest request) {
        if (request == null) throw new BusinessException(ResultCode.PARAM_ERROR, "报工信息不能为空");
        if (isBlank(request.getProductSn())) throw new BusinessException(ResultCode.PARAM_ERROR, "产品SN不能为空");
        if (request.getWorkOrderId() == null) throw new BusinessException(ResultCode.PARAM_ERROR, "请选择工单");
        if (request.getProcessId() == null) throw new BusinessException(ResultCode.PARAM_ERROR, "请选择工序");
        if (request.getEmployeeId() == null && isBlank(request.getEmployeeEmpNo())) throw new BusinessException(ResultCode.PARAM_ERROR, "请输入工号");
        if (request.getEquipmentId() == null) throw new BusinessException(ResultCode.PARAM_ERROR, "请选择设备");
    }

    private Long resolveEmployeeId(ProduceStartRequest request) {
        if (!isBlank(request.getEmployeeEmpNo())) {
            Employee employee = employeeMapper.getByEmpNo(request.getEmployeeEmpNo().trim());
            if (employee == null) throw new BusinessException(ResultCode.PARAM_ERROR, "工号不存在");
            if (employee.getStatus() != null && employee.getStatus() == 0) throw new BusinessException(ResultCode.BUSINESS_ERROR, "该账号已被禁用");
            return employee.getId();
        }
        return request.getEmployeeId();
    }

    private boolean isBlank(String v) { return v == null || v.trim().isEmpty(); }
}
