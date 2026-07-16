package com.shiyou.mes.controller;

import com.shiyou.mes.common.ResultData;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.dto.ReworkCreateRequest;
import com.shiyou.mes.dto.ReworkFinishRequest;
import com.shiyou.mes.security.RequireRole;
import com.shiyou.mes.security.RoleType;
import com.shiyou.mes.service.ReworkTaskService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/rework")
public class ReworkTaskController {
    private final ReworkTaskService service;
    public ReworkTaskController(ReworkTaskService service) { this.service = service; }

    @GetMapping("/list")
    @RequireRole({RoleType.OPERATOR, RoleType.QUALITY, RoleType.ADMIN})
    public ResultData list(PageQuery query, Integer status, HttpServletRequest request) { return ResultData.success(service.list(query, status, request)); }

    @PostMapping
    @RequireRole({RoleType.QUALITY})
    public ResultData create(@RequestBody ReworkCreateRequest body, HttpServletRequest request) { return ResultData.success(service.create(body, request)); }

    @PostMapping("/finish")
    @RequireRole({RoleType.OPERATOR})
    public ResultData finish(@RequestBody ReworkFinishRequest body, HttpServletRequest request) { return ResultData.success(service.finish(body, request)); }

    @PutMapping("/{id}/status/{status}")
    @RequireRole({RoleType.QUALITY})
    public ResultData updateStatus(@PathVariable Long id, @PathVariable Integer status, HttpServletRequest request) { return ResultData.success(service.updateStatus(id, status, request)); }
}
