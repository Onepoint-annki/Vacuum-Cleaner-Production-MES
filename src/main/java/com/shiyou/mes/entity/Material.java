package com.shiyou.mes.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Material {
    private Long id;
    private String materialCode;
    private String materialName;
    private String unit;
    private Integer stockNum;
    private Integer safeStockNum;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}