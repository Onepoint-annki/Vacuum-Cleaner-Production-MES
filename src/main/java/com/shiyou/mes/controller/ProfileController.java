package com.shiyou.mes.controller;

import com.shiyou.mes.common.ResultData;
import com.shiyou.mes.security.RequireRole;
import com.shiyou.mes.security.RoleContext;
import com.shiyou.mes.security.RoleType;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/profile")
public class ProfileController {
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
