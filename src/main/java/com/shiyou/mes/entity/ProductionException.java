package com.shiyou.mes.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ProductionException {
    private Long id;
    private String productSn;
    private Long workOrderId;
    private String orderNo;
    private Long reportUserId;
    private String reportUserName;
    private Long reporterId;
    private String reporterName;
    private String exceptionType;
    private Integer severity;
    private String exceptionDesc;
    private String description;
    private Integer status;
    private String handleResult;
    private Long handlerId;
    private String handlerName;
    private LocalDateTime reportTime;
    private LocalDateTime handleTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
