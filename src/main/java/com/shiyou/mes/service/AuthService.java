package com.shiyou.mes.service;

import com.shiyou.mes.dto.LoginRequest;
import com.shiyou.mes.dto.LoginResponse;

public interface AuthService {
    LoginResponse login(LoginRequest request);
}