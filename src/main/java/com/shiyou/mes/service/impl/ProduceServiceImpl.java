package com.shiyou.mes.service.impl;

import com.shiyou.mes.common.ResultCode;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.dto.ProduceFinishRequest;
import com.shiyou.mes.dto.ProduceStartRequest;
import com.shiyou.mes.entity.Employee;
import com.shiyou.mes.entity.ProduceRecord;
import com.shiyou.mes.entity.ReworkTask;
import com.shiyou.mes.entity.WorkOrder;
import com.shiyou.mes.exception.BusinessException;
import com.shiyou.mes.mapper.EmployeeMapper;
import com.shiyou.mes.mapper.ProduceRecordMapper;
import com.shiyou.mes.mapper.ReworkTaskMapper;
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
    private final ReworkTaskMapper reworkTaskMapper;

    public ProduceServiceImpl(ProduceRecordMapper produceRecordMapper, WorkOrderMapper workOrderMapper, EmployeeMapper employeeMapper, ReworkTaskMapper reworkTaskMapper) {
        this.produceRecordMapper = produceRecordMapper;
        this.workOrderMapper = workOrderMapper;
        this.employeeMapper = employeeMapper;
        this.reworkTaskMapper = reworkTaskMapper;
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
        Long employeeId = resolveEmployeeId(request);
        ReworkTask reworkTask = null;
        boolean reworkProduce = request.getReworkTaskId() != null;
        if (reworkProduce) {
            reworkTask = reworkTaskMapper.getById(request.getReworkTaskId());
            if (reworkTask == null) throw new BusinessException(ResultCode.NOT_FOUND, "返工任务不存在");
            if (reworkTask.getStatus() != null && reworkTask.getStatus() >= 3) throw new BusinessException(ResultCode.BUSINESS_ERROR, "返工任务已结束，不能继续报工");
            if (reworkTask.getOperatorId() == null || !reworkTask.getOperatorId().equals(employeeId)) throw new BusinessException(ResultCode.FORBIDDEN, "只能对分配给本人的返工任务报工");
            if (!request.getWorkOrderId().equals(reworkTask.getWorkOrderId()) || !request.getProductSn().trim().equals(reworkTask.getProductSn())) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "返工报工信息与返工单关联工单或产品SN不一致");
            }
        }
        WorkOrder workOrder = workOrderMapper.getById(request.getWorkOrderId());
        if (workOrder == null) throw new BusinessException(ResultCode.NOT_FOUND, "工单不存在");
        if (!reworkProduce && workOrder.getStatus() != null && workOrder.getStatus() >= 2) throw new BusinessException(ResultCode.BUSINESS_ERROR, "工单已完工或已取消，不能继续生产");
        if (reworkProduce && workOrder.getStatus() != null && workOrder.getStatus() == 3) throw new BusinessException(ResultCode.BUSINESS_ERROR, "工单已取消，不能进行返工报工");
        int planNum = workOrder.getPlanNum() == null ? 0 : workOrder.getPlanNum();
        int finishNum = workOrder.getFinishNum() == null ? 0 : workOrder.getFinishNum();
        if (!reworkProduce && finishNum >= planNum) throw new BusinessException(ResultCode.BUSINESS_ERROR, "工单计划数量已全部生产完成，不能继续报工");
        ProduceRecord record = new ProduceRecord();
        record.setProductSn(request.getProductSn().trim());
        record.setWorkOrderId(request.getWorkOrderId());
        record.setProcessId(request.getProcessId());
        record.setEmployeeId(employeeId);
        record.setEquipmentId(request.getEquipmentId());
        int produceQty = request.getProduceQty() == null || request.getProduceQty() <= 0 ? 1 : request.getProduceQty();
        int remainQty = planNum - finishNum;
        if (!reworkProduce && produceQty > remainQty) throw new BusinessException(ResultCode.BUSINESS_ERROR, "报工数量不能超过工单剩余计划数量");
        record.setProduceQty(produceQty);
        if (reworkProduce) record.setRemark("REWORK_TASK:" + request.getReworkTaskId());
        produceRecordMapper.insert(record);
        if (reworkProduce) {
            reworkTaskMapper.updateStatus(request.getReworkTaskId(), 2);
        } else if (workOrder.getStatus() == null || workOrder.getStatus() == 0) {
            workOrderMapper.updateStatus(workOrder.getId(), 1);
        }
        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean finish(ProduceFinishRequest request) {
        if (request == null || request.getRecordId() == null) throw new BusinessException(ResultCode.PARAM_ERROR, "生产记录编号不能为空");
        ProduceRecord record = produceRecordMapper.getById(request.getRecordId());
        if (record == null) throw new BusinessException(ResultCode.NOT_FOUND, "生产记录不存在");
        if (record.getStatus() != null && record.getStatus() == 1) throw new BusinessException(ResultCode.BUSINESS_ERROR, "该生产记录已结束，不能重复完工");
        WorkOrder workOrder = workOrderMapper.getById(record.getWorkOrderId());
        if (workOrder == null) throw new BusinessException(ResultCode.NOT_FOUND, "返工任务不存在");
        Long reworkTaskId = parseReworkTaskId(record.getRemark());
        int updated = produceRecordMapper.finish(request.getRecordId(), request.getRemark());
        if (updated <= 0) throw new BusinessException(ResultCode.BUSINESS_ERROR, "生产记录状态异常，结束生产失败");
        if (reworkTaskId != null) {
            String result = isBlank(request.getRemark()) ? "返工报工完成" : request.getRemark().trim();
            reworkTaskMapper.finish(reworkTaskId, result);
            return true;
        }
        int planNum = workOrder.getPlanNum() == null ? 0 : workOrder.getPlanNum();
        int finishNum = workOrder.getFinishNum() == null ? 0 : workOrder.getFinishNum();
        if (finishNum >= planNum) throw new BusinessException(ResultCode.BUSINESS_ERROR, "工单计划数量已全部生产完成，不能重复增加完成数量");
        workOrderMapper.increaseFinishNum(record.getWorkOrderId(), record.getProduceQty() == null || record.getProduceQty() <= 0 ? 1 : record.getProduceQty());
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

    private Long parseReworkTaskId(String remark) {
        if (remark == null || !remark.startsWith("REWORK_TASK:")) return null;
        try {
            return Long.valueOf(remark.substring("REWORK_TASK:".length()).trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private boolean isBlank(String v) { return v == null || v.trim().isEmpty(); }
}
