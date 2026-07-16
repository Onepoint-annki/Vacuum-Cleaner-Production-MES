package com.shiyou.mes.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class StorageOut {
    private Long id;
    private Long storageId;
    private String productSn;
    private Long workOrderId;
    private String orderNo;
    private String productModel;
    private String locationCode;
    private Long operatorId;
    private Integer outType;
    private String receiver;
    private String operatorName;
    private LocalDateTime outTime;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
