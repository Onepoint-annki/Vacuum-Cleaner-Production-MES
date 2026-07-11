package com.shiyou.mes.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Process {
    private Long id;
    private String processCode;
    private String processName;
    private String workstation;
    private Integer sortNo;
    private Integer standardSeconds;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}