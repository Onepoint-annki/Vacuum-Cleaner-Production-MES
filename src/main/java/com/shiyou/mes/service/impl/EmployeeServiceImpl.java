package com.shiyou.mes.service.impl;

import com.shiyou.mes.common.ResultCode;
import com.shiyou.mes.entity.Employee;
import com.shiyou.mes.exception.BusinessException;
import com.shiyou.mes.mapper.EmployeeMapper;
import com.shiyou.mes.service.EmployeeService;
import com.shiyou.mes.util.PasswordUtil;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeServiceImpl implements EmployeeService {
    private static final String USERNAME_PATTERN = "^[A-Za-z0-9_]{3,20}$";
    private static final String PASSWORD_PATTERN = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{6,20}$";

    private final EmployeeMapper employeeMapper;

    public EmployeeServiceImpl(EmployeeMapper employeeMapper) {
        this.employeeMapper = employeeMapper;
    }

    @Override
    public List<Employee> getAllEmployees() {
        return employeeMapper.getAllEmployees();
    }

    @Override
    public Employee getById(Long id) {
        return employeeMapper.getById(id);
    }

    @Override
    public boolean save(Employee employee) {
        if (employee == null || isBlank(employee.getUsername()) || isBlank(employee.getPassword())) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }
        validateUsername(employee.getUsername());
        validatePassword(employee.getPassword());
        if (employee.getStatus() == null) {
            employee.setStatus(1);
        }
        employee.setPassword(PasswordUtil.encrypt(employee.getPassword()));
        return employeeMapper.insert(employee) > 0;
    }

    @Override
    public boolean update(Employee employee) {
        if (employee == null || employee.getId() == null || isBlank(employee.getUsername())) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }
        Employee oldEmployee = employeeMapper.getById(employee.getId());
        if (oldEmployee == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        validateUsername(employee.getUsername());
        if (isBlank(employee.getPassword())) {
            employee.setPassword(oldEmployee.getPassword());
        } else {
            validatePassword(employee.getPassword());
            employee.setPassword(PasswordUtil.encrypt(employee.getPassword()));
        }
        return employeeMapper.update(employee) > 0;
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        return employeeMapper.updateStatus(id, status) > 0;
    }

    @Override
    public boolean delete(Long id) {
        return employeeMapper.delete(id) > 0;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private void validateUsername(String username) {
        if (!username.matches(USERNAME_PATTERN)) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }
    }

    private void validatePassword(String password) {
        if (!password.matches(PASSWORD_PATTERN)) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }
    }
}