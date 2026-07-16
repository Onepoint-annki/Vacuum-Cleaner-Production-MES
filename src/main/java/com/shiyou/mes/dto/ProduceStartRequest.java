package com.shiyou.mes.dto;

import lombok.Data;

@Data
public class ProduceStartRequest {
    private Long workOrderId;
    private Long processId;
    private Long employeeId;
    private String employeeEmpNo;
    private Long equipmentId;
    private String productSn;
    private Integer produceQty;
    /** ????????????????? */
    private Long reworkTaskId;
}