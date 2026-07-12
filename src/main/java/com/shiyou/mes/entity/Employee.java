package com.shiyou.mes.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Employee {
    private Long id;
    private String empName;
    private String empNo;
    private String password;
    private String dept;
    private Integer role;
    private String phone;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
