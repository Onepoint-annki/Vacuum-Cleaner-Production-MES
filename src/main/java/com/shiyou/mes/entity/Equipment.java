package com.shiyou.mes.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Equipment {
    private Long id;
    private String equipmentCode;
    private String equipmentName;
    private String workstation;
    private Integer status;
    private LocalDateTime lastMaintainTime;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}