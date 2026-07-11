package com.shiyou.mes.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WorkOrder {
    private Long id;
    private String orderNo;
    private String productModel;
    private Integer planNum;
    private Integer finishNum;
    private Integer status;
    private String remark;
    private LocalDateTime startTime;
    private LocalDateTime finishTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}