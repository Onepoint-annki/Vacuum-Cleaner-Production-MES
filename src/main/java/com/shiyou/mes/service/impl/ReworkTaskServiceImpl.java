package com.shiyou.mes.service.impl;

import com.shiyou.mes.common.ResultCode;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.dto.ReworkCreateRequest;
import com.shiyou.mes.dto.ReworkFinishRequest;
import com.shiyou.mes.entity.ProduceRecord;
import com.shiyou.mes.entity.QualityCheck;
import com.shiyou.mes.entity.ReworkTask;
import com.shiyou.mes.exception.BusinessException;
import com.shiyou.mes.mapper.ProduceRecordMapper;
import com.shiyou.mes.mapper.QualityCheckMapper;
import com.shiyou.mes.mapper.ReworkTaskMapper;
import com.shiyou.mes.security.RoleContext;
import com.shiyou.mes.security.RoleType;
import com.shiyou.mes.service.ReworkTaskService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ReworkTaskServiceImpl implements ReworkTaskService {
    private final ReworkTaskMapper mapper;
    private final QualityCheckMapper qualityMapper;
    private final ProduceRecordMapper produceRecordMapper;

    public ReworkTaskServiceImpl(ReworkTaskMapper mapper, QualityCheckMapper qualityMapper, ProduceRecordMapper produceRecordMapper) {
        this.mapper = mapper;
        this.qualityMapper = qualityMapper;
        this.produceRecordMapper = produceRecordMapper;
    }

    @Override
    public List<ReworkTask> list(PageQuery query, Integer status, HttpServletRequest request) {
        Long operatorId = RoleContext.getRole(request) != null && RoleContext.getRole(request) == RoleType.OPERATOR ? RoleContext.getEmployeeId(request) : null;
        return mapper.list(query.safeKeyword(), operatorId, status, query.offset(), query.limit());
    }

    @Override
    public boolean create(ReworkCreateRequest rb, HttpServletRequest request) {
        if (rb == null || rb.getQualityCheckId() == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请选择不合格质检记录");
        }
        QualityCheck qc = qualityMapper.getById(rb.getQualityCheckId());
        if (qc == null) throw new BusinessException(ResultCode.NOT_FOUND, "质检记录不存在");
        if (qc.getResult() == null || qc.getResult() != 0) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "只能基于不合格质检记录生成返工单");
        }
        if (mapper.getByQualityCheckId(rb.getQualityCheckId()) != null) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "该不合格质检记录已生成返工单");
        }
        if (!notBlank(qc.getProductSn())) throw new BusinessException(ResultCode.PARAM_ERROR, "不合格质检记录缺少产品SN");

        ProduceRecord sourceRecord = produceRecordMapper.getFinishedByProductSn(qc.getProductSn());
        if (sourceRecord == null) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "未找到该产品对应的已完工生产记录，无法自动关联操作工");
        }
        if (sourceRecord.getEmployeeId() == null) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "原生产记录缺少操作工信息，无法派发返工任务");
        }

        Long workOrderId = qc.getWorkOrderId() != null ? qc.getWorkOrderId() : sourceRecord.getWorkOrderId();
        if (workOrderId == null) throw new BusinessException(ResultCode.BUSINESS_ERROR, "不合格质检记录缺少关联工单");
        String reworkRequirement = notBlank(rb.getReworkDesc()) ? rb.getReworkDesc().trim()
                : (notBlank(qc.getDefectDesc()) ? "质检不合格返工：" + qc.getDefectDesc().trim() : "质检不合格返工");

        ReworkTask task = new ReworkTask();
        task.setQualityCheckId(qc.getId());
        task.setProductSn(qc.getProductSn().trim());
        task.setWorkOrderId(workOrderId);
        task.setOperatorId(sourceRecord.getEmployeeId());
        task.setAssignerId(RoleContext.getEmployeeId(request));
        task.setInspectorId(RoleContext.getEmployeeId(request));
        task.setStatus(1);
        task.setDefectDesc(qc.getDefectDesc());
        task.setReworkDesc(reworkRequirement);
        task.setReworkRequirement(reworkRequirement);
        return mapper.insert(task) > 0;
    }

    @Override
    public boolean finish(ReworkFinishRequest rb, HttpServletRequest request) {
        if (rb == null || rb.getId() == null) throw new BusinessException(ResultCode.PARAM_ERROR, "返工任务编号不能为空");
        ReworkTask old = mapper.getById(rb.getId());
        if (old == null) throw new BusinessException(ResultCode.NOT_FOUND, "返工任务不存在");
        if (!RoleContext.getEmployeeId(request).equals(old.getOperatorId())) throw new BusinessException(ResultCode.FORBIDDEN, "该不合格质检记录已生成返工单");
        if (old.getStatus() != null && old.getStatus() >= 3) throw new BusinessException(ResultCode.BUSINESS_ERROR, "该不合格质检记录已生成返工单");
        if (!notBlank(rb.getFinishResult())) throw new BusinessException(ResultCode.PARAM_ERROR, "请输入返工结果");
        return mapper.finish(rb.getId(), rb.getFinishResult().trim()) > 0;
    }

    @Override
    public boolean updateStatus(Long id, Integer status, HttpServletRequest request) {
        if (id == null || status == null) throw new BusinessException(ResultCode.PARAM_ERROR, "返工任务编号和状态不能为空");
        if (status < 0 || status > 4) throw new BusinessException(ResultCode.PARAM_ERROR, "请输入返工结果");
        if (mapper.getById(id) == null) throw new BusinessException(ResultCode.NOT_FOUND, "请输入返工结果");
        return mapper.updateStatus(id, status) > 0;
    }
    private boolean notBlank(String s){ return s != null && !s.trim().isEmpty(); }
    private String trim(String s){ return s == null ? null : s.trim(); }
}
