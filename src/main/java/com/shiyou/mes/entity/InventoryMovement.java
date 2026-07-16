package com.shiyou.mes.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class InventoryMovement {
    private Long id;
    private String productSn;
    private Long workOrderId;
    private String orderNo;
    private String productModel;
    private String locationCode;
    private Integer movementType;
    private Integer qty;
    private String bizNo;
    private Long operatorId;
    private String operatorName;
    private LocalDateTime movementTime;
    private String remark;
    private LocalDateTime createTime;
}
