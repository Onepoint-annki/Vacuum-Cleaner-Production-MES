package com.shiyou.mes.service.impl;

import com.shiyou.mes.common.ResultCode;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.entity.Employee;
import com.shiyou.mes.exception.BusinessException;
import com.shiyou.mes.mapper.EmployeeMapper;
import com.shiyou.mes.service.EmployeeService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeServiceImpl implements EmployeeService {
    private final EmployeeMapper employeeMapper;
    public EmployeeServiceImpl(EmployeeMapper employeeMapper) { this.employeeMapper = employeeMapper; }

    @Override public List<Employee> list(PageQuery query) { return employeeMapper.list(query.getKeyword(), query.getQueryField(), query.offset(), query.limit()); }
    @Override public List<Employee> getAllEmployees() { return employeeMapper.getAllEmployees(); }
    @Override public Employee getById(Long id) { return employeeMapper.getById(id); }

    @Override
    public boolean save(Employee employee) {
        validate(employee, true);
        if (employeeMapper.getByEmpNo(employee.getEmpNo()) != null) throw new BusinessException(ResultCode.BUSINESS_ERROR, "工号已重复");
        if (employee.getStatus() == null) employee.setStatus(1);
        return employeeMapper.insert(employee) > 0;
    }

    @Override
    public boolean update(Employee employee) {
        if (employee == null || employee.getId() == null) throw new BusinessException(ResultCode.PARAM_ERROR, "员工ID不能为空");
        Employee old = employeeMapper.getById(employee.getId());
        if (old == null) throw new BusinessException(ResultCode.NOT_FOUND, "员工不存在");
        validate(employee, false);
        Employee sameNo = employeeMapper.getByEmpNo(employee.getEmpNo());
        if (sameNo != null && !sameNo.getId().equals(employee.getId())) throw new BusinessException(ResultCode.BUSINESS_ERROR, "工号已重复");
        if (isBlank(employee.getPassword())) employee.setPassword(old.getPassword());
        if (employee.getStatus() == null) employee.setStatus(old.getStatus());
        return employeeMapper.update(employee) > 0;
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) throw new BusinessException(ResultCode.PARAM_ERROR, "员工状态只能是启用或禁用");
        return employeeMapper.updateStatus(id, status) > 0;
    }
    @Override public boolean delete(Long id) { return employeeMapper.delete(id) > 0; }

    private void validate(Employee e, boolean requirePassword) {
        if (e == null) throw new BusinessException(ResultCode.PARAM_ERROR, "员工信息不能为空");
        if (isBlank(e.getEmpNo())) throw new BusinessException(ResultCode.PARAM_ERROR, "工号不能为空");
        if (isBlank(e.getEmpName())) throw new BusinessException(ResultCode.PARAM_ERROR, "姓名不能为空");
        if (requirePassword && isBlank(e.getPassword())) throw new BusinessException(ResultCode.PARAM_ERROR, "密码不能为空");
        if (!isBlank(e.getPassword()) && (e.getPassword().length() < 6 || e.getPassword().length() > 20)) throw new BusinessException(ResultCode.PARAM_ERROR, "密码长度必须为6到20位");
        if (e.getRole() == null || e.getRole() < 1 || e.getRole() > 4) throw new BusinessException(ResultCode.PARAM_ERROR, "请选择正确的角色");
    }
    private boolean isBlank(String value) { return value == null || value.trim().isEmpty(); }
}
