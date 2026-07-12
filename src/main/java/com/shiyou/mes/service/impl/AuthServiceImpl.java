package com.shiyou.mes.service.impl;

import com.shiyou.mes.common.ResultCode;
import com.shiyou.mes.dto.LoginRequest;
import com.shiyou.mes.dto.LoginResponse;
import com.shiyou.mes.entity.Employee;
import com.shiyou.mes.exception.BusinessException;
import com.shiyou.mes.mapper.EmployeeMapper;
import com.shiyou.mes.service.AuthService;
import com.shiyou.mes.util.JwtUtil;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {
    private final EmployeeMapper employeeMapper;
    private final JwtUtil jwtUtil;
    public AuthServiceImpl(EmployeeMapper employeeMapper, JwtUtil jwtUtil) { this.employeeMapper = employeeMapper; this.jwtUtil = jwtUtil; }

    @Override
    public LoginResponse login(LoginRequest request) {
        if (request == null || request.getPassword() == null) throw new BusinessException(ResultCode.PARAM_ERROR, "请输入工号和密码");
        String empNo = request.getEmpNo();
        if (empNo == null || empNo.isBlank()) empNo = request.getUsername();
        if (empNo == null || empNo.isBlank()) throw new BusinessException(ResultCode.PARAM_ERROR, "请输入工号");
        Employee employee = employeeMapper.getByEmpNo(empNo.trim());
        if (employee == null) throw new BusinessException(ResultCode.USER_AND_PASSWORD_ERROR, "工号或密码错误");
        if (employee.getStatus() == null || employee.getStatus() != 1) throw new BusinessException(ResultCode.BUSINESS_ERROR, "该账号已被禁用");
        if (employee.getPassword() == null || !employee.getPassword().equals(request.getPassword())) throw new BusinessException(ResultCode.USER_AND_PASSWORD_ERROR, "工号或密码错误");
        LoginResponse response = new LoginResponse();
        response.setToken(jwtUtil.generateToken(employee));
        response.setEmployeeId(employee.getId());
        response.setEmpNo(employee.getEmpNo());
        response.setEmpName(employee.getEmpName());
        response.setRole(employee.getRole());
        response.setRoleName(roleName(employee.getRole()));
        return response;
    }
    private String roleName(Integer role) {
        if (role == null) return "未知角色";
        return switch (role) { case 1 -> "操作工"; case 2 -> "质检员"; case 3 -> "管理员"; case 4 -> "仓管员"; default -> "未知角色"; };
    }
}
