package com.shiyou.mes.dto;

import lombok.Data;

@Data
public class QualityCheckRequest {
    private String productSn;
    private Long workOrderId;
    private String orderNo;
    private Long inspectorId;
    private String inspectorEmpNo;
    private Integer result;
    private String defectDesc;
}