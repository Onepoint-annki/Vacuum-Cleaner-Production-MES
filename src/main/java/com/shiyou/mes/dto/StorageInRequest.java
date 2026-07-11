package com.shiyou.mes.dto;

import lombok.Data;

@Data
public class StorageInRequest {
    private String productSn;
    private Long workOrderId;
    private Long operatorId;
    private String locationCode;
}