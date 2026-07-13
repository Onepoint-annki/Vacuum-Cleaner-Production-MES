package com.shiyou.mes.controller;

import com.shiyou.mes.common.ResultData;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.dto.EmployeeView;
import com.shiyou.mes.entity.Employee;
import com.shiyou.mes.security.RequireRole;
import com.shiyou.mes.security.RoleType;
import com.shiyou.mes.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;

@Tag(name = "员工管理", description = "维护员工档案、工号、明文密码、角色和启用状态")
@RestController
@RequestMapping("/employee")
public class EmployeeController {
    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) { this.employeeService = employeeService; }

    @Operation(summary = "查询员工列表", description = "支持按查询项和关键字筛选员工")
    @GetMapping("/list")
    @RequireRole({RoleType.ADMIN})
    public ResultData list(PageQuery query) {
        return ResultData.success(employeeService.list(query).stream().map(EmployeeView::from).collect(Collectors.toList()));
    }

    @Operation(summary = "查询员工详情", description = "根据员工ID查看员工信息")
    @GetMapping("/{id}")
    @RequireRole({RoleType.ADMIN})
    public ResultData detail(@PathVariable Long id) { return ResultData.success(EmployeeView.from(employeeService.getById(id))); }

    @Operation(summary = "新增员工", description = "新增员工并设置工号、密码、部门和角色")
    @PostMapping
    @RequireRole({RoleType.ADMIN})
    public ResultData save(@RequestBody Employee employee) { return ResultData.success(employeeService.save(employee)); }

    @Operation(summary = "修改员工", description = "修改员工基础信息；密码为空时保持原密码不变")
    @PutMapping
    @RequireRole({RoleType.ADMIN})
    public ResultData update(@RequestBody Employee employee) { return ResultData.success(employeeService.update(employee)); }

    @Operation(summary = "修改员工状态", description = "启用或禁用员工账号")
    @PutMapping("/{id}/status/{status}")
    @RequireRole({RoleType.ADMIN})
    public ResultData updateStatus(@PathVariable Long id, @PathVariable Integer status) { return ResultData.success(employeeService.updateStatus(id, status)); }

    @Operation(summary = "删除员工", description = "删除员工档案信息")
    @DeleteMapping("/{id}")
    @RequireRole({RoleType.ADMIN})
    public ResultData delete(@PathVariable Long id) { return ResultData.success(employeeService.delete(id)); }
}
