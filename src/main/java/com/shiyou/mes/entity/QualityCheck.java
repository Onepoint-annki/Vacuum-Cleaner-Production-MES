package com.shiyou.mes.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class QualityCheck {
    private Long id;
    private String productSn;
    private Long workOrderId;
    private String orderNo;
    private String productModel;
    private Long inspectorId;
    private String inspectorName;
    private Integer result;
    private Integer checkQty;
    private Integer passQty;
    private Integer failQty;
    private String defectDesc;
    private Integer checkType;
    private Long originalCheckId;
    private Long reworkTaskId;
    private String reworkNo;
    private String generatedReworkNo;
    private Integer originalResult;
    private LocalDateTime checkTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}