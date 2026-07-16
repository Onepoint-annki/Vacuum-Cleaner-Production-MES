package com.shiyou.mes.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ProduceRecord {
    private Long id;
    private String productSn;
    private Long workOrderId;
    private String orderNo;
    private Long processId;
    private String processName;
    private Long employeeId;
    private String employeeName;
    private Long equipmentId;
    private String equipmentName;
    private Integer produceQty;
    private Integer status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}