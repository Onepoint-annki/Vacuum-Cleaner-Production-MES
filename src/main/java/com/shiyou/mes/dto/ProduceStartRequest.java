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
    /** 返工任务编号；普通生产报工时为空 */
    private Long reworkTaskId;
}