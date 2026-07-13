package com.shiyou.mes.dto;

import lombok.Data;

@Data
public class StorageInRequest {
    private String productSn;
    private Long workOrderId;
    private String orderNo;
    private Long operatorId;
    private String operatorEmpNo;
    private String locationCode;
}