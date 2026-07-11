package com.shiyou.mes.controller;

import com.shiyou.mes.common.ResultData;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.dto.QualityCheckRequest;
import com.shiyou.mes.entity.QualityCheck;
import com.shiyou.mes.security.RequireRole;
import com.shiyou.mes.security.RoleType;
import com.shiyou.mes.service.QualityCheckService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "质量检验", description = "质检员登记产品质检结果和查看质检统计")
@RestController
@RequestMapping("/quality")
public class QualityCheckController {
    private final QualityCheckService qualityCheckService;

    public QualityCheckController(QualityCheckService qualityCheckService) {
        this.qualityCheckService = qualityCheckService;
    }

    @Operation(summary = "查询质检记录", description = "管理员或质检员查看产品质检历史记录")
    @GetMapping("/list")
    @RequireRole({RoleType.ADMIN, RoleType.QUALITY})
    public ResultData list(PageQuery query, Long workOrderId, Integer result) {
        return ResultData.success(qualityCheckService.list(query, workOrderId, result));
    }

    @Operation(summary = "查询质检详情", description = "根据质检记录 ID 查看产品 SN、检验员、检验结果和缺陷描述")
    @GetMapping("/{id}")
    @RequireRole({RoleType.ADMIN, RoleType.QUALITY})
    public ResultData detail(@PathVariable Long id) {
        return ResultData.success(qualityCheckService.getById(id));
    }

    @Operation(summary = "登记质检结果", description = "质检员对产品 SN 登记合格或不合格结果")
    @PostMapping("/check")
    @RequireRole({RoleType.QUALITY})
    public ResultData check(@RequestBody QualityCheckRequest request) {
        return ResultData.success(qualityCheckService.check(request));
    }

    @Operation(summary = "修改质检记录", description = "管理员维护或修正质检结果和缺陷描述")
    @PutMapping
    @RequireRole({RoleType.ADMIN})
    public ResultData update(@RequestBody QualityCheck qualityCheck) {
        return ResultData.success(qualityCheckService.update(qualityCheck));
    }

    @Operation(summary = "删除质检记录", description = "管理员删除质检历史记录")
    @DeleteMapping("/{id}")
    @RequireRole({RoleType.ADMIN})
    public ResultData delete(@PathVariable Long id) {
        return ResultData.success(qualityCheckService.delete(id));
    }

    @Operation(summary = "查看质检统计", description = "查看质检数量、合格数量和合格率等统计信息")
    @GetMapping("/statistics")
    @RequireRole({RoleType.ADMIN, RoleType.QUALITY})
    public ResultData statistics() {
        return ResultData.success(qualityCheckService.statistics());
    }
}