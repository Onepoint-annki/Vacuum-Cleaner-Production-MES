package com.shiyou.mes.service;

import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.entity.Employee;

import java.util.List;

public interface EmployeeService {
    List<Employee> list(PageQuery query);
    List<Employee> getAllEmployees();
    Employee getById(Long id);
    boolean save(Employee employee);
    boolean update(Employee employee);
    boolean updateStatus(Long id, Integer status);
    boolean delete(Long id);
}
