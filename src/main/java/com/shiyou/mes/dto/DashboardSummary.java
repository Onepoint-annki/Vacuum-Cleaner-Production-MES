package com.shiyou.mes.dto;

import lombok.Data;

@Data
public class DashboardSummary {
    private Long workOrderTotal;
    private Long runningWorkOrderTotal;
    private Long todayProduceTotal;
    private Long pendingQualityTotal;
    private Long equipmentFaultTotal;
    private Long materialLowStockTotal;
}