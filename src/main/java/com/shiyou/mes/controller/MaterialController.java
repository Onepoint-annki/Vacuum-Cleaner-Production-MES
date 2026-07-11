package com.shiyou.mes.controller;

import com.shiyou.mes.common.ResultData;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.entity.Material;
import com.shiyou.mes.security.RequireRole;
import com.shiyou.mes.security.RoleType;
import com.shiyou.mes.service.MaterialService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "物料管理", description = "维护物料编码、库存数量和安全库存")
@RestController
@RequestMapping("/material")
@RequireRole({RoleType.ADMIN})
public class MaterialController {
    private final MaterialService materialService;

    public MaterialController(MaterialService materialService) {
        this.materialService = materialService;
    }

    @Operation(summary = "查询物料列表", description = "管理员查看物料库存和安全库存信息")
    @GetMapping("/list")
    public ResultData list(PageQuery query) {
        return ResultData.success(materialService.list(query));
    }

    @Operation(summary = "查询物料详情", description = "根据物料 ID 查看物料编码、库存和安全库存信息")
    @GetMapping("/{id}")
    public ResultData detail(@PathVariable Long id) {
        return ResultData.success(materialService.getById(id));
    }

    @Operation(summary = "新增物料", description = "管理员新增生产所需物料信息")
    @PostMapping
    public ResultData save(@RequestBody Material material) {
        return ResultData.success(materialService.save(material));
    }

    @Operation(summary = "修改物料", description = "管理员修改物料名称、单位、库存和状态")
    @PutMapping
    public ResultData update(@RequestBody Material material) {
        return ResultData.success(materialService.update(material));
    }

    @Operation(summary = "删除物料", description = "管理员删除物料基础资料")
    @DeleteMapping("/{id}")
    public ResultData delete(@PathVariable Long id) {
        return ResultData.success(materialService.delete(id));
    }
}