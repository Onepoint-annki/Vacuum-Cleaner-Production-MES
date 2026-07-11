package com.shiyou.mes.controller;

import com.shiyou.mes.common.ResultData;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.entity.Process;
import com.shiyou.mes.security.RequireRole;
import com.shiyou.mes.security.RoleType;
import com.shiyou.mes.service.ProcessService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "工序管理", description = "维护吸尘器生产工序、工位和标准工时")
@RestController
@RequestMapping("/process")
public class ProcessController {
    private final ProcessService processService;

    public ProcessController(ProcessService processService) {
        this.processService = processService;
    }

    @Operation(summary = "查询工序列表", description = "管理员和操作工查看生产工序信息")
    @GetMapping("/list")
    @RequireRole({RoleType.ADMIN, RoleType.OPERATOR})
    public ResultData list(PageQuery query) {
        return ResultData.success(processService.list(query));
    }

    @Operation(summary = "查询工序详情", description = "根据工序 ID 查看工序、工位和标准工时信息")
    @GetMapping("/{id}")
    @RequireRole({RoleType.ADMIN, RoleType.OPERATOR})
    public ResultData detail(@PathVariable Long id) {
        return ResultData.success(processService.getById(id));
    }

    @Operation(summary = "新增工序", description = "管理员新增生产工序和工位信息")
    @PostMapping
    @RequireRole({RoleType.ADMIN})
    public ResultData save(@RequestBody Process process) {
        return ResultData.success(processService.save(process));
    }

    @Operation(summary = "修改工序", description = "管理员修改工序名称、排序、工位和标准工时")
    @PutMapping
    @RequireRole({RoleType.ADMIN})
    public ResultData update(@RequestBody Process process) {
        return ResultData.success(processService.update(process));
    }

    @Operation(summary = "删除工序", description = "管理员删除生产工序基础资料")
    @DeleteMapping("/{id}")
    @RequireRole({RoleType.ADMIN})
    public ResultData delete(@PathVariable Long id) {
        return ResultData.success(processService.delete(id));
    }
}