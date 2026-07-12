package com.shiyou.mes.controller;

import com.shiyou.mes.common.ResultData;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.entity.Employee;
import com.shiyou.mes.security.RequireRole;
import com.shiyou.mes.security.RoleType;
import com.shiyou.mes.service.EmployeeService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/employee")
public class EmployeeController {
    private final EmployeeService employeeService;
    public EmployeeController(EmployeeService employeeService) { this.employeeService = employeeService; }

    @GetMapping("/list")
    @RequireRole({RoleType.ADMIN, RoleType.OPERATOR, RoleType.QUALITY, RoleType.WAREHOUSE})
    public ResultData list(PageQuery query) { return ResultData.success(employeeService.list(query)); }

    @GetMapping("/{id}")
    @RequireRole({RoleType.ADMIN})
    public ResultData detail(@PathVariable Long id) { return ResultData.success(employeeService.getById(id)); }

    @PostMapping
    @RequireRole({RoleType.ADMIN})
    public ResultData save(@RequestBody Employee employee) { return ResultData.success(employeeService.save(employee)); }

    @PutMapping
    @RequireRole({RoleType.ADMIN})
    public ResultData update(@RequestBody Employee employee) { return ResultData.success(employeeService.update(employee)); }

    @PutMapping("/{id}/status/{status}")
    @RequireRole({RoleType.ADMIN})
    public ResultData updateStatus(@PathVariable Long id, @PathVariable Integer status) { return ResultData.success(employeeService.updateStatus(id, status)); }

    @DeleteMapping("/{id}")
    @RequireRole({RoleType.ADMIN})
    public ResultData delete(@PathVariable Long id) { return ResultData.success(employeeService.delete(id)); }
}
