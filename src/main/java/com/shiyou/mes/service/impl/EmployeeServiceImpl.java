package com.shiyou.mes.service.impl;

import com.shiyou.mes.common.ResultCode;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.entity.Employee;
import com.shiyou.mes.exception.BusinessException;
import com.shiyou.mes.mapper.EmployeeMapper;
import com.shiyou.mes.service.EmployeeService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Pattern;

@Service
public class EmployeeServiceImpl implements EmployeeService {
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{6,20}$");

    private final EmployeeMapper employeeMapper;

    public EmployeeServiceImpl(EmployeeMapper employeeMapper) {
        this.employeeMapper = employeeMapper;
    }

    @Override
    public List<Employee> list(PageQuery query) {
        return employeeMapper.list(query.safeKeyword(), query.safeQueryField(), query.offset(), query.limit());
    }

    @Override
    public List<Employee> getAllEmployees() { return employeeMapper.getAllEmployees(); }

    @Override
    public Employee getById(Long id) {
        Employee employee = employeeMapper.getById(id);
        if (employee == null) throw new BusinessException(ResultCode.NOT_FOUND, "员工不存在");
        return employee;
    }

    @Override
    public boolean save(Employee employee) {
        validateForSave(employee, true);
        if (employee.getStatus() == null) employee.setStatus(1);
        try {
            return employeeMapper.insert(employee) > 0;
        } catch (DuplicateKeyException e) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "工号已重复");
        }
    }

    @Override
    public boolean update(Employee employee) {
        if (employee == null || employee.getId() == null) throw new BusinessException(ResultCode.PARAM_ERROR, "员工ID不能为空");
        Employee oldEmployee = employeeMapper.getById(employee.getId());
        if (oldEmployee == null) throw new BusinessException(ResultCode.NOT_FOUND, "员工不存在");
        validateForSave(employee, false);
        if (isBlank(employee.getPassword())) employee.setPassword(oldEmployee.getPassword());
        if (employee.getStatus() == null) employee.setStatus(oldEmployee.getStatus());
        try {
            return employeeMapper.update(employee) > 0;
        } catch (DuplicateKeyException e) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "工号已重复");
        }
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        if (id == null) throw new BusinessException(ResultCode.PARAM_ERROR, "员工ID不能为空");
        if (status == null || (status != 0 && status != 1)) throw new BusinessException(ResultCode.PARAM_ERROR, "员工状态只能为启用或禁用");
        if (employeeMapper.updateStatus(id, status) <= 0) throw new BusinessException(ResultCode.NOT_FOUND, "员工不存在");
        return true;
    }

    @Override
    public boolean delete(Long id) {
        if (employeeMapper.delete(id) <= 0) throw new BusinessException(ResultCode.NOT_FOUND, "员工不存在");
        return true;
    }

    private void validateForSave(Employee employee, boolean requirePassword) {
        if (employee == null) throw new BusinessException(ResultCode.PARAM_ERROR, "员工信息不能为空");
        if (isBlank(employee.getEmpName())) throw new BusinessException(ResultCode.PARAM_ERROR, "必填字段不能为空");
        if (isBlank(employee.getEmpNo())) throw new BusinessException(ResultCode.PARAM_ERROR, "必填字段不能为空");
        if (employee.getEmpNo().length() > 50) throw new BusinessException(ResultCode.PARAM_ERROR, "工号长度不能超过50个字符");
        if (employee.getRole() == null || employee.getRole() < 1 || employee.getRole() > 4) throw new BusinessException(ResultCode.PARAM_ERROR, "角色不合法");
        if (requirePassword && isBlank(employee.getPassword())) throw new BusinessException(ResultCode.PARAM_ERROR, "必填字段不能为空");
        if (!isBlank(employee.getPassword())) validatePassword(employee.getPassword());
    }

    private void validatePassword(String password) {
        String value = password == null ? "" : password.trim();
        if (!PASSWORD_PATTERN.matcher(value).matches()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "密码必须 6 到 20 位，且必须同时包含字母和数字");
        }
    }

    private boolean isBlank(String value) { return value == null || value.trim().isEmpty(); }
}
