package com.shiyou.mes.service.impl;

import com.shiyou.mes.common.ResultCode;
import com.shiyou.mes.dto.LoginRequest;
import com.shiyou.mes.dto.LoginResponse;
import com.shiyou.mes.entity.Employee;
import com.shiyou.mes.exception.BusinessException;
import com.shiyou.mes.mapper.EmployeeMapper;
import com.shiyou.mes.service.AuthService;
import com.shiyou.mes.util.JwtUtil;
import com.shiyou.mes.util.PasswordUtil;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {
    private final EmployeeMapper employeeMapper;
    private final JwtUtil jwtUtil;

    public AuthServiceImpl(EmployeeMapper employeeMapper, JwtUtil jwtUtil) {
        this.employeeMapper = employeeMapper;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        if (request == null || request.getUsername() == null || request.getPassword() == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }
        Employee employee = employeeMapper.getByUsername(request.getUsername());
        if (employee == null || employee.getStatus() == null || employee.getStatus() != 1) {
            throw new BusinessException(ResultCode.USER_AND_PASSWORD_ERROR);
        }
        if (!PasswordUtil.matches(request.getPassword(), employee.getPassword())) {
            throw new BusinessException(ResultCode.USER_AND_PASSWORD_ERROR);
        }

        LoginResponse response = new LoginResponse();
        response.setToken(jwtUtil.generateToken(employee));
        response.setEmployeeId(employee.getId());
        response.setUsername(employee.getUsername());
        response.setEmpName(employee.getEmpName());
        response.setRole(employee.getRole());
        response.setRoleName(roleName(employee.getRole()));
        return response;
    }

    private String roleName(Integer role) {
        if (role == null) {
            return "未知角色";
        }
        return switch (role) {
            case 1 -> "操作工";
            case 2 -> "质检员";
            case 3 -> "管理员";
            case 4 -> "仓管员";
            default -> "未知角色";
        };
    }
}