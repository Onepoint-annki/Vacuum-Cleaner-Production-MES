package com.shiyou.mes.controller;

import com.shiyou.mes.common.ResultData;
import com.shiyou.mes.security.RequireRole;
import com.shiyou.mes.security.RoleContext;
import com.shiyou.mes.security.RoleType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@Tag(name = "公共接口", description = "查看当前登录员工身份和后端连接状态")
@RestController
@RequestMapping("/profile")
public class ProfileController {
    @Operation(summary = "查看当前登录身份", description = "返回当前请求头中的工号、姓名、角色和员工ID")
    @GetMapping("/me")
    @RequireRole({RoleType.OPERATOR, RoleType.QUALITY, RoleType.ADMIN, RoleType.WAREHOUSE})
    public ResultData me(HttpServletRequest request) {
        Map<String, Object> data = new HashMap<>();
        data.put("empNo", RoleContext.getEmpNo(request));
        data.put("empName", RoleContext.getEmpName(request));
        data.put("role", RoleContext.getRole(request));
        data.put("employeeId", RoleContext.getEmployeeId(request));
        return ResultData.success(data);
    }
}
