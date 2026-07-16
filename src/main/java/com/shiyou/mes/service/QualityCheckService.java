package com.shiyou.mes.service;

import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.dto.QualityCheckRequest;
import com.shiyou.mes.entity.QualityCheck;
import com.shiyou.mes.entity.ReworkTask;

import java.util.List;
import java.util.Map;

public interface QualityCheckService {
    List<QualityCheck> list(PageQuery query, Long workOrderId, Integer result);

    QualityCheck getById(Long id);

    boolean check(QualityCheckRequest request);

    List<ReworkTask> pendingRecheck(PageQuery query, Long workOrderId);

    boolean recheck(QualityCheckRequest request);

    boolean update(QualityCheck qualityCheck);

    boolean delete(Long id);

    Map<String, Object> statistics();
}