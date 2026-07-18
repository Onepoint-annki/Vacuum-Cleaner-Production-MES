package com.shiyou.mes.dto;

import lombok.Data;

@Data
public class ProductionExceptionRequest {
    private Long id;
    private String productSn;
    private Long workOrderId;
    private String exceptionType;
    private String exceptionDesc;
}
