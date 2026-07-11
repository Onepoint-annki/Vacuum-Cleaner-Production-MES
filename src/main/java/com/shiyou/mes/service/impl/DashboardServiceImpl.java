package com.shiyou.mes.service.impl;

import com.shiyou.mes.dto.DashboardSummary;
import com.shiyou.mes.mapper.EquipmentMapper;
import com.shiyou.mes.mapper.MaterialMapper;
import com.shiyou.mes.mapper.ProduceRecordMapper;
import com.shiyou.mes.mapper.WorkOrderMapper;
import com.shiyou.mes.service.DashboardService;
import org.springframework.stereotype.Service;

@Service
public class DashboardServiceImpl implements DashboardService {
    private final WorkOrderMapper workOrderMapper;
    private final ProduceRecordMapper produceRecordMapper;
    private final EquipmentMapper equipmentMapper;
    private final MaterialMapper materialMapper;

    public DashboardServiceImpl(WorkOrderMapper workOrderMapper, ProduceRecordMapper produceRecordMapper, EquipmentMapper equipmentMapper, MaterialMapper materialMapper) {
        this.workOrderMapper = workOrderMapper;
        this.produceRecordMapper = produceRecordMapper;
        this.equipmentMapper = equipmentMapper;
        this.materialMapper = materialMapper;
    }

    @Override
    public DashboardSummary summary() {
        DashboardSummary summary = new DashboardSummary();
        summary.setWorkOrderTotal(workOrderMapper.countAll());
        summary.setRunningWorkOrderTotal(workOrderMapper.countRunning());
        summary.setTodayProduceTotal(produceRecordMapper.countTodayFinished());
        summary.setPendingQualityTotal(produceRecordMapper.countPendingQuality());
        summary.setEquipmentFaultTotal(equipmentMapper.countFault());
        summary.setMaterialLowStockTotal(materialMapper.countLowStock());
        return summary;
    }
}