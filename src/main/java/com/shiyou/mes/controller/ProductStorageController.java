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

@Tag(name = "成品入库", description = "仓管员对质检合格产品进行入库和库存查询")
@RestController
@RequestMapping("/storage")
public class ProductStorageController {
    private final ProductStorageService productStorageService;

    public ProductStorageController(ProductStorageService productStorageService) {
        this.productStorageService = productStorageService;
    }

    @Operation(summary = "查询入库记录", description = "管理员或仓管员查看成品入库历史")
    @GetMapping("/list")
    @RequireRole({RoleType.ADMIN, RoleType.WAREHOUSE})
    public ResultData list(PageQuery query, String locationCode) {
        return ResultData.success(productStorageService.list(query, locationCode));
    }

    @Operation(summary = "查询入库详情", description = "根据入库记录 ID 查看产品 SN、工单、库位和入库人员")
    @GetMapping("/{id}")
    @RequireRole({RoleType.ADMIN, RoleType.WAREHOUSE})
    public ResultData detail(@PathVariable Long id) {
        return ResultData.success(productStorageService.getById(id));
    }

    @Operation(summary = "成品入库", description = "仓管员将质检合格的产品登记入库")
    @PostMapping("/in")
    @RequireRole({RoleType.WAREHOUSE})
    public ResultData storageIn(@RequestBody StorageInRequest request) {
        return ResultData.success(productStorageService.storageIn(request));
    }

    @Operation(summary = "修改入库记录", description = "管理员维护或修正成品入库记录")
    @PutMapping
    @RequireRole({RoleType.ADMIN})
    public ResultData update(@RequestBody ProductStorage storage) {
        return ResultData.success(productStorageService.update(storage));
    }

    @Operation(summary = "删除入库记录", description = "管理员删除成品入库记录")
    @DeleteMapping("/{id}")
    @RequireRole({RoleType.ADMIN})
    public ResultData delete(@PathVariable Long id) {
        return ResultData.success(productStorageService.delete(id));
    }

    @Operation(summary = "查看库存汇总", description = "按库位或型号查看成品库存汇总信息")
    @GetMapping("/summary")
    @RequireRole({RoleType.ADMIN, RoleType.WAREHOUSE})
    public ResultData stockSummary() {
        return ResultData.success(productStorageService.stockSummary());
    }
}