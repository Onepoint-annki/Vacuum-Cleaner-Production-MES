package com.shiyou.mes.service;

import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.dto.ProduceFinishRequest;
import com.shiyou.mes.dto.ProduceStartRequest;
import com.shiyou.mes.entity.ProduceRecord;

import java.util.List;

public interface ProduceService {
    List<ProduceRecord> list(PageQuery query, Long workOrderId, Integer status);

    ProduceRecord getById(Long id);

    List<ProduceRecord> pendingQuality(PageQuery query, Long workOrderId);

    ProduceRecord start(ProduceStartRequest request);

    boolean finish(ProduceFinishRequest request);

    boolean update(ProduceRecord record);

    boolean delete(Long id);
}