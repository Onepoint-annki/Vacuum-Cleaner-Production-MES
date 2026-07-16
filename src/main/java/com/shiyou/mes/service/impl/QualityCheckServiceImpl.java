package com.shiyou.mes.service.impl;

import com.shiyou.mes.common.ResultCode;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.dto.QualityCheckRequest;
import com.shiyou.mes.entity.Employee;
import com.shiyou.mes.entity.ProduceRecord;
import com.shiyou.mes.entity.QualityCheck;
import com.shiyou.mes.entity.ReworkTask;
import com.shiyou.mes.entity.WorkOrder;
import com.shiyou.mes.exception.BusinessException;
import com.shiyou.mes.mapper.EmployeeMapper;
import com.shiyou.mes.mapper.ProduceRecordMapper;
import com.shiyou.mes.mapper.QualityCheckMapper;
import com.shiyou.mes.mapper.ReworkTaskMapper;
import com.shiyou.mes.mapper.WorkOrderMapper;
import com.shiyou.mes.service.QualityCheckService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class QualityCheckServiceImpl implements QualityCheckService {
    private final QualityCheckMapper qualityCheckMapper;
    private final ProduceRecordMapper produceRecordMapper;
    private final EmployeeMapper employeeMapper;
    private final WorkOrderMapper workOrderMapper;
    private final ReworkTaskMapper reworkTaskMapper;

    public QualityCheckServiceImpl(QualityCheckMapper qualityCheckMapper, ProduceRecordMapper produceRecordMapper,
                                   EmployeeMapper employeeMapper, WorkOrderMapper workOrderMapper,
                                   ReworkTaskMapper reworkTaskMapper) {
        this.qualityCheckMapper = qualityCheckMapper;
        this.produceRecordMapper = produceRecordMapper;
        this.employeeMapper = employeeMapper;
        this.workOrderMapper = workOrderMapper;
        this.reworkTaskMapper = reworkTaskMapper;
    }

    @Override
    public List<QualityCheck> list(PageQuery query, Long workOrderId, Integer result) {
        return qualityCheckMapper.list(query.safeKeyword(), query.safeQueryField(), workOrderId, result, query.offset(), query.limit());
    }

    @Override
    public QualityCheck getById(Long id) {
        QualityCheck qualityCheck = qualityCheckMapper.getById(id);
        if (qualityCheck == null) throw new BusinessException(ResultCode.NOT_FOUND, "质检记录不存在");
        return qualityCheck;
    }

    @Override
    public boolean check(QualityCheckRequest request) {
        validateCheck(request);
        if (qualityCheckMapper.getInitialByProductSn(request.getProductSn()) != null) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "该产品已登记初检结果，如需重新检验请走返工后复检流程");
        }
        ProduceRecord record = produceRecordMapper.getFinishedByProductSn(request.getProductSn());
        if (record == null) throw new BusinessException(ResultCode.BUSINESS_ERROR, "该产品尚未完成生产，不能登记质检");
        validateWorkOrderMatch(request, record);
        Long inspectorId = resolveInspectorId(request);
        QualityCheck qualityCheck = buildQualityCheck(request, record.getWorkOrderId(), inspectorId, 0, null, null, record.getProduceQty());
        try { return qualityCheckMapper.insert(qualityCheck) > 0; }
        catch (DuplicateKeyException e) { throw new BusinessException(ResultCode.BUSINESS_ERROR, "该产品已登记质检结果"); }
    }

    @Override
    public List<ReworkTask> pendingRecheck(PageQuery query, Long workOrderId) {
        return reworkTaskMapper.pendingRecheck(query.safeKeyword(), workOrderId, query.offset(), query.limit());
    }

    @Override
    public boolean recheck(QualityCheckRequest request) {
        validateCheck(request);
        if (request.getReworkTaskId() == null) throw new BusinessException(ResultCode.PARAM_ERROR, "请选择已完成的返工任务");
        ReworkTask reworkTask = reworkTaskMapper.getById(request.getReworkTaskId());
        if (reworkTask == null) throw new BusinessException(ResultCode.NOT_FOUND, "返工任务不存在");
        if (reworkTask.getStatus() == null || reworkTask.getStatus() != 3) throw new BusinessException(ResultCode.BUSINESS_ERROR, "返工任务未完成，不能发起复检");
        if (qualityCheckMapper.getRecheckByReworkTaskId(reworkTask.getId()) != null) throw new BusinessException(ResultCode.BUSINESS_ERROR, "该返工任务已登记复检结果");
        QualityCheck original = qualityCheckMapper.getById(reworkTask.getQualityCheckId());
        if (original == null || original.getResult() == null || original.getResult() != 0) throw new BusinessException(ResultCode.BUSINESS_ERROR, "未找到返工任务关联的原始不合格质检记录");
        if (!reworkTask.getProductSn().equals(request.getProductSn().trim())) throw new BusinessException(ResultCode.PARAM_ERROR, "复检产品SN与返工任务不一致");
        if (request.getWorkOrderId() != null && !request.getWorkOrderId().equals(reworkTask.getWorkOrderId())) throw new BusinessException(ResultCode.PARAM_ERROR, "复检工单与返工任务不一致");
        if (!isBlank(request.getOrderNo())) {
            WorkOrder workOrder = workOrderMapper.getByOrderNo(request.getOrderNo().trim());
            if (workOrder == null) throw new BusinessException(ResultCode.PARAM_ERROR, "工单不存在");
            if (!workOrder.getId().equals(reworkTask.getWorkOrderId())) throw new BusinessException(ResultCode.PARAM_ERROR, "工单编号与返工任务不一致");
        }
        ProduceRecord record = produceRecordMapper.getFinishedByProductSn(reworkTask.getProductSn());
        Long inspectorId = resolveInspectorId(request);
        QualityCheck qualityCheck = buildQualityCheck(request, reworkTask.getWorkOrderId(), inspectorId, 1, original.getId(), reworkTask.getId(), record == null ? 1 : record.getProduceQty());
        return qualityCheckMapper.insert(qualityCheck) > 0;
    }

    @Override
    public boolean update(QualityCheck qualityCheck) {
        if (qualityCheck == null || qualityCheck.getId() == null || qualityCheckMapper.getById(qualityCheck.getId()) == null) throw new BusinessException(ResultCode.NOT_FOUND, "质检记录不存在");
        if (isBlank(qualityCheck.getProductSn())) throw new BusinessException(ResultCode.PARAM_ERROR, "产品SN不能为空");
        if (qualityCheck.getCheckType() == null) qualityCheck.setCheckType(0);
        validateQtyEquals(qualityCheck.getCheckQty(), qualityCheck.getPassQty(), qualityCheck.getFailQty());
        return qualityCheckMapper.update(qualityCheck) > 0;
    }

    @Override
    public boolean delete(Long id) {
        if (qualityCheckMapper.delete(id) <= 0) throw new BusinessException(ResultCode.NOT_FOUND, "质检记录不存在");
        return true;
    }

    @Override
    public Map<String, Object> statistics() {
        // 复检按普通质检记录参与统计，不再按 check_type 做特殊排除。
        // 统计口径统一使用 check_qty/pass_qty/fail_qty。
        long total = qualityCheckMapper.countAll();
        long pass = qualityCheckMapper.countPass();
        long fail = qualityCheckMapper.countFail();
        Map<String, Object> map = new HashMap<>();
        map.put("total", total);
        map.put("pass", pass);
        map.put("fail", fail);
        map.put("passRate", total == 0 ? BigDecimal.ZERO : BigDecimal.valueOf(pass * 100.0 / total).setScale(2, RoundingMode.HALF_UP));
        map.put("defectRate", total == 0 ? BigDecimal.ZERO : BigDecimal.valueOf(fail * 100.0 / total).setScale(2, RoundingMode.HALF_UP));
        map.put("defectTop", qualityCheckMapper.defectTop());
        return map;
    }

    private void validateWorkOrderMatch(QualityCheckRequest request, ProduceRecord record) {
        if (request.getWorkOrderId() != null && !request.getWorkOrderId().equals(record.getWorkOrderId())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "产品SN与所选工单不匹配");
        }
        if (!isBlank(request.getOrderNo())) {
            WorkOrder workOrder = workOrderMapper.getByOrderNo(request.getOrderNo().trim());
            if (workOrder == null) throw new BusinessException(ResultCode.PARAM_ERROR, "工单不存在");
            if (!workOrder.getId().equals(record.getWorkOrderId())) throw new BusinessException(ResultCode.PARAM_ERROR, "工单编号与产品SN不匹配");
        }
    }

    private QualityCheck buildQualityCheck(QualityCheckRequest request, Long workOrderId, Long inspectorId, Integer checkType,
                                           Long originalCheckId, Long reworkTaskId, Integer defaultQty) {
        QualityCheck qualityCheck = new QualityCheck();
        qualityCheck.setProductSn(request.getProductSn().trim());
        qualityCheck.setWorkOrderId(workOrderId);
        qualityCheck.setInspectorId(inspectorId);
        qualityCheck.setResult(request.getResult());
        int checkQty = request.getCheckQty() == null || request.getCheckQty() <= 0 ? (defaultQty == null || defaultQty <= 0 ? 1 : defaultQty) : request.getCheckQty();
        int passQty = request.getPassQty() == null ? (request.getResult() != null && request.getResult() == 1 ? checkQty : 0) : request.getPassQty();
        int failQty = request.getFailQty() == null ? (request.getResult() != null && request.getResult() == 0 ? checkQty : Math.max(0, checkQty - passQty)) : request.getFailQty();
        if (passQty < 0 || failQty < 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "合格数量和不合格数量不能小于0");
        }
        if (passQty + failQty != checkQty) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "合格数量与不合格数量之和必须等于检验数量");
        }
        qualityCheck.setCheckQty(checkQty);
        qualityCheck.setPassQty(passQty);
        qualityCheck.setFailQty(failQty);
        qualityCheck.setDefectDesc(request.getDefectDesc());
        qualityCheck.setCheckType(checkType);
        qualityCheck.setOriginalCheckId(originalCheckId);
        qualityCheck.setReworkTaskId(reworkTaskId);
        return qualityCheck;
    }

    private void validateQtyEquals(Integer checkQty, Integer passQty, Integer failQty) {
        if (checkQty == null || checkQty <= 0) throw new BusinessException(ResultCode.PARAM_ERROR, "检验数量必须大于0");
        int pass = passQty == null ? 0 : passQty;
        int fail = failQty == null ? 0 : failQty;
        if (pass < 0 || fail < 0) throw new BusinessException(ResultCode.PARAM_ERROR, "合格数量和不合格数量不能小于0");
        if (pass + fail != checkQty) throw new BusinessException(ResultCode.PARAM_ERROR, "合格数量与不合格数量之和必须等于检验数量");
    }

    private void validateCheck(QualityCheckRequest request) {
        if (request == null) throw new BusinessException(ResultCode.PARAM_ERROR, "质检信息不能为空");
        if (isBlank(request.getProductSn())) throw new BusinessException(ResultCode.PARAM_ERROR, "产品SN不能为空");
        if (request.getInspectorId() == null && isBlank(request.getInspectorEmpNo())) throw new BusinessException(ResultCode.PARAM_ERROR, "质检员不能为空");
        if (request.getResult() == null || (request.getResult() != 0 && request.getResult() != 1)) throw new BusinessException(ResultCode.PARAM_ERROR, "质检结果只能为合格或不合格");
        if (request.getResult() == 0 && isBlank(request.getDefectDesc())) throw new BusinessException(ResultCode.PARAM_ERROR, "不合格时必须填写缺陷描述");
    }

    private Long resolveInspectorId(QualityCheckRequest request) {
        if (!isBlank(request.getInspectorEmpNo())) {
            Employee employee = employeeMapper.getByEmpNo(request.getInspectorEmpNo().trim());
            if (employee == null) throw new BusinessException(ResultCode.PARAM_ERROR, "质检员工号不存在");
            if (employee.getStatus() != null && employee.getStatus() == 0) throw new BusinessException(ResultCode.BUSINESS_ERROR, "该账号已被禁用");
            return employee.getId();
        }
        return request.getInspectorId();
    }

    private boolean isBlank(String v) { return v == null || v.trim().isEmpty(); }
}
