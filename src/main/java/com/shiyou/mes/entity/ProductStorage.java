package com.shiyou.mes.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ProductStorage {
    private Long id;
    private String productSn;
    private Long workOrderId;
    private String orderNo;
    private String productModel;
    private String locationCode;
    private Long operatorId;
    private String operatorName;
    private LocalDateTime storageTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}