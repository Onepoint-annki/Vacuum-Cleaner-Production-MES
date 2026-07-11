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

    public ProduceServiceImpl(ProduceRecordMapper produceRecordMapper, WorkOrderMapper workOrderMapper) {
        this.produceRecordMapper = produceRecordMapper;
        this.workOrderMapper = workOrderMapper;
    }

    @Override
    public List<ProduceRecord> list(PageQuery query, Long workOrderId, Integer status) {
        return produceRecordMapper.list(query.getKeyword(), workOrderId, status, query.offset(), query.limit());
    }

    @Override
    public ProduceRecord getById(Long id) {
        ProduceRecord record = produceRecordMapper.getById(id);
        if (record == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return record;
    }

    @Override
    public List<ProduceRecord> pendingQuality(PageQuery query, Long workOrderId) {
        return produceRecordMapper.pendingQuality(workOrderId, query.offset(), query.limit());
    }

    @Override
    public ProduceRecord start(ProduceStartRequest request) {
        WorkOrder workOrder = workOrderMapper.getById(request.getWorkOrderId());
        if (workOrder == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        if (workOrder.getStatus() != null && workOrder.getStatus() >= 2) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR);
        }
        ProduceRecord record = new ProduceRecord();
        record.setProductSn(request.getProductSn());
        record.setWorkOrderId(request.getWorkOrderId());
        record.setProcessId(request.getProcessId());
        record.setEmployeeId(request.getEmployeeId());
        record.setEquipmentId(request.getEquipmentId());
        produceRecordMapper.insert(record);
        if (workOrder.getStatus() == null || workOrder.getStatus() == 0) {
            workOrderMapper.updateStatus(workOrder.getId(), 1);
        }
        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean finish(ProduceFinishRequest request) {
        ProduceRecord record = produceRecordMapper.getById(request.getRecordId());
        if (record == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        int updated = produceRecordMapper.finish(request.getRecordId(), request.getRemark());
        if (updated <= 0) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR);
        }
        workOrderMapper.increaseFinishNum(record.getWorkOrderId());
        return true;
    }

    @Override
    public boolean update(ProduceRecord record) {
        if (record.getId() == null || produceRecordMapper.getById(record.getId()) == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return produceRecordMapper.update(record) > 0;
    }

    @Override
    public boolean delete(Long id) {
        if (produceRecordMapper.delete(id) <= 0) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return true;
    }
}