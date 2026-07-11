package com.shiyou.mes.controller;

import com.shiyou.mes.common.ResultData;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.dto.WorkOrderCreateRequest;
import com.shiyou.mes.entity.WorkOrder;
import com.shiyou.mes.security.RequireRole;
import com.shiyou.mes.security.RoleType;
import com.shiyou.mes.service.WorkOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "生产工单", description = "创建、查询和维护吸尘器生产工单")
@RestController
@RequestMapping("/work-order")
public class WorkOrderController {
    private final WorkOrderService workOrderService;

    public WorkOrderController(WorkOrderService workOrderService) {
        this.workOrderService = workOrderService;
    }

    @Operation(summary = "查询工单列表", description = "所有角色可查看生产工单和工单进度")
    @GetMapping("/list")
    @RequireRole({RoleType.ADMIN, RoleType.OPERATOR, RoleType.QUALITY, RoleType.WAREHOUSE})
    public ResultData list(PageQuery query, Integer status) {
        return ResultData.success(workOrderService.list(query, status));
    }

    @Operation(summary = "查询工单详情", description = "根据工单 ID 查看工单详细信息")
    @GetMapping("/{id}")
    @RequireRole({RoleType.ADMIN, RoleType.OPERATOR, RoleType.QUALITY, RoleType.WAREHOUSE})
    public ResultData detail(@PathVariable Long id) {
        return ResultData.success(workOrderService.getById(id));
    }

    @Operation(summary = "创建工单", description = "管理员创建新的吸尘器生产工单")
    @PostMapping
    @RequireRole({RoleType.ADMIN})
    public ResultData create(@RequestBody WorkOrderCreateRequest request) {
        return ResultData.success(workOrderService.create(request));
    }

    @Operation(summary = "修改工单", description = "管理员修改工单产品型号、计划数量和备注")
    @PutMapping
    @RequireRole({RoleType.ADMIN})
    public ResultData update(@RequestBody WorkOrder workOrder) {
        return ResultData.success(workOrderService.update(workOrder));
    }

    @Operation(summary = "修改工单状态", description = "管理员调整工单状态：未开工、生产中、完工或作废")
    @PutMapping("/{id}/status/{status}")
    @RequireRole({RoleType.ADMIN})
    public ResultData updateStatus(@PathVariable Long id, @PathVariable Integer status) {
        return ResultData.success(workOrderService.updateStatus(id, status));
    }

    @Operation(summary = "删除工单", description = "管理员删除生产工单记录")
    @DeleteMapping("/{id}")
    @RequireRole({RoleType.ADMIN})
    public ResultData delete(@PathVariable Long id) {
        return ResultData.success(workOrderService.delete(id));
    }
}