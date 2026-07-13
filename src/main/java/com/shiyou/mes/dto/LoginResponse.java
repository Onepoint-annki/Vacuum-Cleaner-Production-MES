package com.shiyou.mes.dto;

import lombok.Data;

@Data
public class LoginResponse {
    private String token;
    private Long tokenExpiresAt;
    private Long employeeId;
    private String empNo;
    private String empName;
    private Integer role;
    private String roleName;
}
