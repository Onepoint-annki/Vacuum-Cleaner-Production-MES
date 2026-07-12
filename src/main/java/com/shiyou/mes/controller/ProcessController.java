package com.shiyou.mes.controller;

import com.shiyou.mes.common.ResultData;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.entity.Process;
import com.shiyou.mes.security.RequireRole;
import com.shiyou.mes.security.RoleType;
import com.shiyou.mes.service.ProcessService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/process")
public class ProcessController {
    private final ProcessService processService;
    public ProcessController(ProcessService processService) { this.processService = processService; }

    @GetMapping("/list")
    @RequireRole({RoleType.ADMIN, RoleType.OPERATOR})
    public ResultData list(PageQuery query) { return ResultData.success(processService.list(query)); }

    @GetMapping("/{id}")
    @RequireRole({RoleType.ADMIN, RoleType.OPERATOR})
    public ResultData detail(@PathVariable Long id) { return ResultData.success(processService.getById(id)); }

    @PostMapping
    @RequireRole({RoleType.ADMIN})
    public ResultData save(@RequestBody Process process) { return ResultData.success(processService.save(process)); }

    @PutMapping
    @RequireRole({RoleType.ADMIN})
    public ResultData update(@RequestBody Process process) { return ResultData.success(processService.update(process)); }

    @PutMapping("/{id}/status/{status}")
    @RequireRole({RoleType.ADMIN})
    public ResultData updateStatus(@PathVariable Long id, @PathVariable Integer status) { return ResultData.success(processService.updateStatus(id, status)); }

    @DeleteMapping("/{id}")
    @RequireRole({RoleType.ADMIN})
    public ResultData delete(@PathVariable Long id) { return ResultData.success(processService.delete(id)); }
}
