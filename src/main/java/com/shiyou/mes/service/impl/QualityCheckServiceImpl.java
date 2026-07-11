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

    public QualityCheckServiceImpl(QualityCheckMapper qualityCheckMapper, ProduceRecordMapper produceRecordMapper) {
        this.qualityCheckMapper = qualityCheckMapper;
        this.produceRecordMapper = produceRecordMapper;
    }

    @Override
    public List<QualityCheck> list(PageQuery query, Long workOrderId, Integer result) {
        return qualityCheckMapper.list(query.getKeyword(), workOrderId, result, query.offset(), query.limit());
    }

    @Override
    public QualityCheck getById(Long id) {
        QualityCheck qualityCheck = qualityCheckMapper.getById(id);
        if (qualityCheck == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return qualityCheck;
    }

    @Override
    public boolean check(QualityCheckRequest request) {
        if (qualityCheckMapper.getByProductSn(request.getProductSn()) != null) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR);
        }
        List<ProduceRecord> records = produceRecordMapper.list(request.getProductSn(), request.getWorkOrderId(), 1, 0, 1);
        if (records.isEmpty()) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR);
        }
        QualityCheck qualityCheck = new QualityCheck();
        qualityCheck.setProductSn(request.getProductSn());
        qualityCheck.setWorkOrderId(request.getWorkOrderId());
        qualityCheck.setInspectorId(request.getInspectorId());
        qualityCheck.setResult(request.getResult());
        qualityCheck.setDefectDesc(request.getDefectDesc());
        return qualityCheckMapper.insert(qualityCheck) > 0;
    }

    @Override
    public boolean update(QualityCheck qualityCheck) {
        if (qualityCheck.getId() == null || qualityCheckMapper.getById(qualityCheck.getId()) == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return qualityCheckMapper.update(qualityCheck) > 0;
    }

    @Override
    public boolean delete(Long id) {
        if (qualityCheckMapper.delete(id) <= 0) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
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
}