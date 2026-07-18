package com.shiyou.mes.controller;

import com.shiyou.mes.common.ResultData;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.dto.StorageInRequest;
import com.shiyou.mes.entity.ProductStorage;
import com.shiyou.mes.security.RequireRole;
import com.shiyou.mes.security.RoleType;
import com.shiyou.mes.service.ProductStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "成品库存", description = "成品入库、库存查询和库存统计")
@RestController
@RequestMapping("/storage")
public class ProductStorageController {
    private final ProductStorageService productStorageService;

    public ProductStorageController(ProductStorageService productStorageService) {
        this.productStorageService = productStorageService;
    }

    @Operation(summary = "查询入库记录")
    @GetMapping("/list")
    @RequireRole({RoleType.ADMIN, RoleType.WAREHOUSE})
    public ResultData list(PageQuery query, String locationCode) {
        return ResultData.success(productStorageService.list(query, locationCode));
    }

    @Operation(summary = "查询入库详情")
    @GetMapping("/{id:\\d+}")
    @RequireRole({RoleType.ADMIN, RoleType.WAREHOUSE})
    public ResultData detail(@PathVariable Long id) {
        return ResultData.success(productStorageService.getById(id));
    }

    @Operation(summary = "查询可入库产品", description = "查询最新质检结果为合格且尚未入库的产品，供成品入库下拉选择")
    @GetMapping("/pending-in/products")
    @RequireRole({RoleType.ADMIN, RoleType.WAREHOUSE})
    public ResultData pendingIn(PageQuery query) {
        return ResultData.success(productStorageService.pendingIn(query));
    }

    @Operation(summary = "查询可出库库存记录", description = "查询已入库且尚未出库的库存记录，供成品出库下拉选择")
    @GetMapping("/available-out")
    @RequireRole({RoleType.ADMIN, RoleType.WAREHOUSE})
    public ResultData availableOut(PageQuery query) {
        return ResultData.success(productStorageService.availableForOut(query));
    }

    @Operation(summary = "成品入库")
    @PostMapping("/in")
    @RequireRole({RoleType.WAREHOUSE})
    public ResultData storageIn(@RequestBody StorageInRequest request) {
        return ResultData.success(productStorageService.storageIn(request));
    }

    @Operation(summary = "修改入库记录")
    @PutMapping
    @RequireRole({RoleType.ADMIN})
    public ResultData update(@RequestBody ProductStorage storage) {
        return ResultData.success(productStorageService.update(storage));
    }

    @Operation(summary = "删除入库记录")
    @DeleteMapping("/{id:\\d+}")
    @RequireRole({RoleType.ADMIN})
    public ResultData delete(@PathVariable Long id) {
        return ResultData.success(productStorageService.delete(id));
    }

    @Operation(summary = "库存统计")
    @GetMapping("/summary")
    @RequireRole({RoleType.ADMIN, RoleType.WAREHOUSE})
    public ResultData stockSummary() {
        return ResultData.success(productStorageService.stockSummary());
    }
}
