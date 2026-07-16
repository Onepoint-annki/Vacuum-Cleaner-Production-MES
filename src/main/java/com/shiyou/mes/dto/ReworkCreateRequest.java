package com.shiyou.mes.dto;

import lombok.Data;

@Data
public class ReworkCreateRequest {
    private Long qualityCheckId;
    private String productSn;
    private Long workOrderId;
    private Long operatorId;
    private String operatorEmpNo;
    private String reworkDesc;
}
