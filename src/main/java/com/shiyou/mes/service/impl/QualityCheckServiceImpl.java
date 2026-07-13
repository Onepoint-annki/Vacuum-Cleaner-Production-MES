package com.shiyou.mes.service.impl;

import com.shiyou.mes.common.ResultCode;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.dto.QualityCheckRequest;
import com.shiyou.mes.entity.ProduceRecord;
import com.shiyou.mes.entity.Employee;
import com.shiyou.mes.entity.QualityCheck;
import com.shiyou.mes.entity.WorkOrder;
import com.shiyou.mes.exception.BusinessException;
import com.shiyou.mes.mapper.EmployeeMapper;
import com.shiyou.mes.mapper.ProduceRecordMapper;
import com.shiyou.mes.mapper.WorkOrderMapper;
import com.shiyou.mes.mapper.QualityCheckMapper;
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

    public QualityCheckServiceImpl(QualityCheckMapper qualityCheckMapper, ProduceRecordMapper produceRecordMapper, EmployeeMapper employeeMapper, WorkOrderMapper workOrderMapper) {
        this.qualityCheckMapper = qualityCheckMapper;
        this.produceRecordMapper = produceRecordMapper;
        this.employeeMapper = employeeMapper;
        this.workOrderMapper = workOrderMapper;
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
        if (qualityCheckMapper.getByProductSn(request.getProductSn()) != null) throw new BusinessException(ResultCode.BUSINESS_ERROR, "该产品已登记质检结果");
        ProduceRecord record = produceRecordMapper.getFinishedByProductSn(request.getProductSn());
        if (record == null) throw new BusinessException(ResultCode.BUSINESS_ERROR, "该产品尚未完成生产，不能登记质检");
        if (request.getWorkOrderId() != null && !request.getWorkOrderId().equals(record.getWorkOrderId())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "产品SN与所选工单不匹配");
        }
        if (!isBlank(request.getOrderNo())) {
            WorkOrder workOrder = workOrderMapper.getByOrderNo(request.getOrderNo().trim());
            if (workOrder == null) throw new BusinessException(ResultCode.PARAM_ERROR, "???????");
            if (!workOrder.getId().equals(record.getWorkOrderId())) throw new BusinessException(ResultCode.PARAM_ERROR, "???????SN???");
        }
        Long inspectorId = resolveInspectorId(request);
        QualityCheck qualityCheck = new QualityCheck();
        qualityCheck.setProductSn(request.getProductSn().trim());
        qualityCheck.setWorkOrderId(record.getWorkOrderId());
        qualityCheck.setInspectorId(inspectorId);
        qualityCheck.setResult(request.getResult());
        qualityCheck.setDefectDesc(request.getDefectDesc());
        try { return qualityCheckMapper.insert(qualityCheck) > 0; }
        catch (DuplicateKeyException e) { throw new BusinessException(ResultCode.BUSINESS_ERROR, "该产品已登记质检结果"); }
    }

    @Override
    public boolean update(QualityCheck qualityCheck) {
        if (qualityCheck == null || qualityCheck.getId() == null || qualityCheckMapper.getById(qualityCheck.getId()) == null) throw new BusinessException(ResultCode.NOT_FOUND, "质检记录不存在");
        if (isBlank(qualityCheck.getProductSn())) throw new BusinessException(ResultCode.PARAM_ERROR, "产品SN不能为空");
        if (qualityCheck.getResult() == null || (qualityCheck.getResult() != 0 && qualityCheck.getResult() != 1)) throw new BusinessException(ResultCode.PARAM_ERROR, "质检结果只能为合格或不合格");
        return qualityCheckMapper.update(qualityCheck) > 0;
    }

    @Override
    public boolean delete(Long id) {
        if (qualityCheckMapper.delete(id) <= 0) throw new BusinessException(ResultCode.NOT_FOUND, "质检记录不存在");
        return true;
    }

    @Override
    public Map<String, Object> statistics() {
        long total = qualityCheckMapper.countAll();
        long pass = qualityCheckMapper.countPass();
        BigDecimal passRate = total == 0 ? BigDecimal.ZERO : BigDecimal.valueOf(pass).multiply(BigDecimal.valueOf(100)).divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("pass", pass);
        result.put("fail", total - pass);
        result.put("passRate", passRate);
        result.put("defectTop", qualityCheckMapper.defectTop());
        return result;
    }

    private void validateCheck(QualityCheckRequest request) {
        if (request == null) throw new BusinessException(ResultCode.PARAM_ERROR, "质检信息不能为空");
        if (isBlank(request.getProductSn())) throw new BusinessException(ResultCode.PARAM_ERROR, "产品SN不能为空");
        if (request.getInspectorId() == null) throw new BusinessException(ResultCode.PARAM_ERROR, "质检员不能为空");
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
