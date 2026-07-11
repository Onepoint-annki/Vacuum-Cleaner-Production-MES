package com.shiyou.mes.dto;

import lombok.Data;

@Data
public class QualityCheckRequest {
    private String productSn;
    private Long workOrderId;
    private Long inspectorId;
    private Integer result;
    private String defectDesc;
}