package com.shiyou.mes.dto;

import lombok.Data;

@Data
public class LoginResponse {
    private String token;
    private Long employeeId;
    private String username;
    private String empName;
    private Integer role;
    private String roleName;
}