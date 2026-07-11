package com.shiyou.mes.controller;

import com.shiyou.mes.common.ResultData;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.dto.ProduceFinishRequest;
import com.shiyou.mes.dto.ProduceStartRequest;
import com.shiyou.mes.entity.ProduceRecord;
import com.shiyou.mes.security.RequireRole;
import com.shiyou.mes.security.RoleType;
import com.shiyou.mes.service.ProduceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "生产报工", description = "操作工进行开始生产、结束生产和生产记录查询")
@RestController
@RequestMapping("/produce")
public class ProduceController {
    private final ProduceService produceService;

    public ProduceController(ProduceService produceService) {
        this.produceService = produceService;
    }

    @Operation(summary = "查询生产记录", description = "管理员或操作工查看生产报工记录")
    @GetMapping("/records")
    @RequireRole({RoleType.ADMIN, RoleType.OPERATOR})
    public ResultData records(PageQuery query, Long workOrderId, Integer status) {
        return ResultData.success(produceService.list(query, workOrderId, status));
    }

    @Operation(summary = "查询生产记录详情", description = "根据生产记录 ID 查看产品 SN、工单、工序、员工、设备和时间信息")
    @GetMapping("/records/{id}")
    @RequireRole({RoleType.ADMIN, RoleType.OPERATOR})
    public ResultData detail(@PathVariable Long id) {
        return ResultData.success(produceService.getById(id));
    }

    @Operation(summary = "查询待质检产品", description = "查询已经完成生产但还未质检的产品")
    @GetMapping("/pending-quality")
    @RequireRole({RoleType.ADMIN, RoleType.QUALITY})
    public ResultData pendingQuality(PageQuery query, Long workOrderId) {
        return ResultData.success(produceService.pendingQuality(query, workOrderId));
    }

    @Operation(summary = "开始生产", description = "操作工录入产品 SN，选择工单、工序、员工和设备后开始生产")
    @PostMapping("/start")
    @RequireRole({RoleType.OPERATOR})
    public ResultData start(@RequestBody ProduceStartRequest request) {
        return ResultData.success(produceService.start(request));
    }

    @Operation(summary = "结束生产", description = "操作工结束当前生产记录，并更新工单完成数量")
    @PostMapping("/finish")
    @RequireRole({RoleType.OPERATOR})
    public ResultData finish(@RequestBody ProduceFinishRequest request) {
        return ResultData.success(produceService.finish(request));
    }

    @Operation(summary = "修改生产记录", description = "管理员维护或修正生产报工记录")
    @PutMapping("/records")
    @RequireRole({RoleType.ADMIN})
    public ResultData update(@RequestBody ProduceRecord record) {
        return ResultData.success(produceService.update(record));
    }

    @Operation(summary = "删除生产记录", description = "管理员删除生产报工记录")
    @DeleteMapping("/records/{id}")
    @RequireRole({RoleType.ADMIN})
    public ResultData delete(@PathVariable Long id) {
        return ResultData.success(produceService.delete(id));
    }
}