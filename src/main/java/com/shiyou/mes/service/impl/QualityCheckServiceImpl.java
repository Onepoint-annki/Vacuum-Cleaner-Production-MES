package com.shiyou.mes.service.impl;

import com.shiyou.mes.common.ResultCode;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.dto.QualityCheckRequest;
import com.shiyou.mes.entity.ProduceRecord;
import com.shiyou.mes.entity.QualityCheck;
import com.shiyou.mes.exception.BusinessException;
import com.shiyou.mes.mapper.ProduceRecordMapper;
import com.shiyou.mes.mapper.QualityCheckMapper;
import com.shiyou.mes.service.QualityCheckService;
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
    public QualityCheckServiceImpl(QualityCheckMapper qualityCheckMapper, ProduceRecordMapper produceRecordMapper) { this.qualityCheckMapper = qualityCheckMapper; this.produceRecordMapper = produceRecordMapper; }
    @Override public List<QualityCheck> list(PageQuery query, Long workOrderId, Integer result) { return qualityCheckMapper.list(query.getKeyword(), workOrderId, result, query.offset(), query.limit()); }
    @Override public QualityCheck getById(Long id) { QualityCheck q = qualityCheckMapper.getById(id); if (q == null) throw new BusinessException(ResultCode.NOT_FOUND, "质检记录不存在"); return q; }
    @Override public boolean check(QualityCheckRequest r) { if (r == null) throw new BusinessException(ResultCode.PARAM_ERROR, "质检信息不能为空"); if (r.getProductSn() == null || r.getProductSn().isBlank()) throw new BusinessException(ResultCode.PARAM_ERROR, "产品SN不能为空"); if (r.getInspectorId() == null) throw new BusinessException(ResultCode.PARAM_ERROR, "质检员不能为空"); if (r.getResult() == null || (r.getResult() != 0 && r.getResult() != 1)) throw new BusinessException(ResultCode.PARAM_ERROR, "请选择质检结果"); if (r.getResult() == 0 && (r.getDefectDesc() == null || r.getDefectDesc().isBlank())) throw new BusinessException(ResultCode.PARAM_ERROR, "不合格时必须填写缺陷描述"); if (qualityCheckMapper.getByProductSn(r.getProductSn()) != null) throw new BusinessException(ResultCode.BUSINESS_ERROR, "该产品已登记质检结果"); List<ProduceRecord> records = produceRecordMapper.list(r.getProductSn(), r.getWorkOrderId(), 1, 0, 1); if (records.isEmpty()) throw new BusinessException(ResultCode.BUSINESS_ERROR, "未找到已完成生产记录，不能质检"); ProduceRecord pr = records.get(0); QualityCheck q = new QualityCheck(); q.setProductSn(r.getProductSn()); q.setWorkOrderId(r.getWorkOrderId() == null ? pr.getWorkOrderId() : r.getWorkOrderId()); q.setInspectorId(r.getInspectorId()); q.setResult(r.getResult()); q.setDefectDesc(r.getDefectDesc()); return qualityCheckMapper.insert(q) > 0; }
    @Override public boolean update(QualityCheck q) { if (q.getId() == null || qualityCheckMapper.getById(q.getId()) == null) throw new BusinessException(ResultCode.NOT_FOUND, "质检记录不存在"); return qualityCheckMapper.update(q) > 0; }
    @Override public boolean delete(Long id) { if (qualityCheckMapper.delete(id) <= 0) throw new BusinessException(ResultCode.NOT_FOUND, "质检记录不存在"); return true; }
    @Override public Map<String, Object> statistics() { long total = qualityCheckMapper.countAll(); long pass = qualityCheckMapper.countPass(); BigDecimal passRate = total == 0 ? BigDecimal.ZERO : BigDecimal.valueOf(pass).multiply(BigDecimal.valueOf(100)).divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP); Map<String, Object> result = new HashMap<>(); result.put("检验总数", total); result.put("合格数量", pass); result.put("不合格数量", total - pass); result.put("合格率", passRate); result.put("缺陷排行", qualityCheckMapper.defectTop()); result.put("total", total); result.put("pass", pass); result.put("fail", total - pass); result.put("passRate", passRate); result.put("defectTop", qualityCheckMapper.defectTop()); return result; }
}
