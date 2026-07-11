package com.shiyou.mes.dto;

import lombok.Data;

@Data
public class ProduceStartRequest {
    private Long workOrderId;
    private Long processId;
    private Long employeeId;
    private Long equipmentId;
    private String productSn;
}