package com.shiyou.mes.controller;

import com.shiyou.mes.common.ResultData;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.entity.Equipment;
import com.shiyou.mes.security.RequireRole;
import com.shiyou.mes.security.RoleType;
import com.shiyou.mes.service.EquipmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "设备管理", description = "维护生产设备台账和设备运行状态")
@RestController
@RequestMapping("/equipment")
public class EquipmentController {
    private final EquipmentService equipmentService;

    public EquipmentController(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    @Operation(summary = "查询设备列表", description = "管理员和操作工查看生产设备信息")
    @GetMapping("/list")
    @RequireRole({RoleType.ADMIN, RoleType.OPERATOR})
    public ResultData list(PageQuery query) {
        return ResultData.success(equipmentService.list(query));
    }

    @Operation(summary = "查询设备详情", description = "根据设备 ID 查看单台设备的台账信息")
    @GetMapping("/{id}")
    @RequireRole({RoleType.ADMIN, RoleType.OPERATOR})
    public ResultData detail(@PathVariable Long id) {
        return ResultData.success(equipmentService.getById(id));
    }

    @Operation(summary = "新增设备", description = "管理员新增设备台账信息")
    @PostMapping
    @RequireRole({RoleType.ADMIN})
    public ResultData save(@RequestBody Equipment equipment) {
        return ResultData.success(equipmentService.save(equipment));
    }

    @Operation(summary = "修改设备", description = "管理员修改设备名称、工位、备注等信息")
    @PutMapping
    @RequireRole({RoleType.ADMIN})
    public ResultData update(@RequestBody Equipment equipment) {
        return ResultData.success(equipmentService.update(equipment));
    }

    @Operation(summary = "修改设备状态", description = "管理员修改设备状态：正常、维保、故障或停用")
    @PutMapping("/{id}/status/{status}")
    @RequireRole({RoleType.ADMIN})
    public ResultData updateStatus(@PathVariable Long id, @PathVariable Integer status) {
        return ResultData.success(equipmentService.updateStatus(id, status));
    }

    @Operation(summary = "删除设备", description = "管理员删除设备台账信息")
    @DeleteMapping("/{id}")
    @RequireRole({RoleType.ADMIN})
    public ResultData delete(@PathVariable Long id) {
        return ResultData.success(equipmentService.delete(id));
    }
}