package com.shiyou.mes.service.impl;

import com.shiyou.mes.common.ResultCode;
import com.shiyou.mes.dto.DashboardDetailResponse;
import com.shiyou.mes.dto.DashboardSummary;
import com.shiyou.mes.exception.BusinessException;
import com.shiyou.mes.mapper.EquipmentMapper;
import com.shiyou.mes.mapper.MaterialMapper;
import com.shiyou.mes.mapper.ProduceRecordMapper;
import com.shiyou.mes.mapper.WorkOrderMapper;
import com.shiyou.mes.service.DashboardService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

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

    @Override
    public DashboardDetailResponse detail(String type, LocalDate startDate, LocalDate endDate) {
        String detailType = type == null ? "" : type.trim();
        DashboardDetailResponse response = new DashboardDetailResponse();
        response.setType(detailType);
        Map<String, Object> filters = new LinkedHashMap<>();
        if (startDate != null) filters.put("startDate", startDate);
        if (endDate != null) filters.put("endDate", endDate);
        response.setFilters(filters);
        int limit = 200;
        switch (detailType) {
            case "workOrderTotal" -> {
                response.setTitle("全部工单明细");
                response.setDescription("展示当前系统中的全部工单记录");
                response.setRecords(workOrderMapper.list("", "all", null, 0, limit));
            }
            case "runningWorkOrderTotal" -> {
                response.setTitle("生产中工单明细");
                response.setDescription("展示当前正在生产中的工单记录");
                filters.put("status", 1);
                response.setRecords(workOrderMapper.list("", "all", 1, 0, limit));
            }
            case "todayProduceTotal" -> {
                response.setTitle("完成产量明细");
                response.setDescription("展示指定时间范围内已完成的生产记录");
                response.setRecords(produceRecordMapper.listFinishedByDateRange(startDate, endDate, 0, limit));
            }
            case "pendingQualityTotal" -> {
                response.setTitle("待检任务明细");
                response.setDescription("展示生产完成后尚未进行质检的任务记录");
                response.setRecords(produceRecordMapper.pendingQuality("", "all", null, 0, limit));
            }
            case "equipmentFaultTotal" -> {
                response.setTitle("异常设备明细");
                response.setDescription("展示当前处于异常状态的设备记录");
                filters.put("status", 2);
                response.setRecords(equipmentMapper.listFault(0, limit));
            }
            case "materialLowStockTotal" -> {
                response.setTitle("低库存物料明细");
                response.setDescription("展示当前库存低于或等于安全库存的物料记录");
                response.setRecords(materialMapper.listLowStock(0, limit));
            }
            default -> throw new BusinessException(ResultCode.PARAM_ERROR, "不支持的看板详情类型");
        }
        return response;
    }
}