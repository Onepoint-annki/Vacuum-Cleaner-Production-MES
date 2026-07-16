package com.shiyou.mes.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ReworkTask {
    private Long id;
    private String reworkNo;
    private Integer qualityCheckType;
    private LocalDateTime qualityCheckTime;
    private String relatedReworkNo;
    private Long qualityCheckId;
    private String productSn;
    private Long workOrderId;
    private String orderNo;
    private Long inspectorId;
    private String inspectorName;
    private Long operatorId;
    private String operatorName;
    private Long assignerId;
    private String assignerName;
    private Integer status;
    private String defectDesc;
    private String reworkDesc;
    private String reworkRequirement;
    private String finishResult;
    private String reworkResult;
    private LocalDateTime assignTime;
    private LocalDateTime finishTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
