package com.shiyou.mes.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String empNo;
    private String username; // 兼容旧前端请求，后续统一使用 empNo
    private String password;
}
