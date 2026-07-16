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

@Tag(name = "????", description = "???????????????????")
@RestController
@RequestMapping("/storage")
public class ProductStorageController {
    private final ProductStorageService productStorageService;

    public ProductStorageController(ProductStorageService productStorageService) {
        this.productStorageService = productStorageService;
    }

    @Operation(summary = "??????")
    @GetMapping("/list")
    @RequireRole({RoleType.ADMIN, RoleType.WAREHOUSE})
    public ResultData list(PageQuery query, String locationCode) {
        return ResultData.success(productStorageService.list(query, locationCode));
    }

    @Operation(summary = "??????")
    @GetMapping("/{id:\\d+}")
    @RequireRole({RoleType.ADMIN, RoleType.WAREHOUSE})
    public ResultData detail(@PathVariable Long id) {
        return ResultData.success(productStorageService.getById(id));
    }

    @Operation(summary = "????")
    @PostMapping("/in")
    @RequireRole({RoleType.WAREHOUSE})
    public ResultData storageIn(@RequestBody StorageInRequest request) {
        return ResultData.success(productStorageService.storageIn(request));
    }

    @Operation(summary = "??????")
    @PutMapping
    @RequireRole({RoleType.ADMIN})
    public ResultData update(@RequestBody ProductStorage storage) {
        return ResultData.success(productStorageService.update(storage));
    }

    @Operation(summary = "??????")
    @DeleteMapping("/{id:\\d+}")
    @RequireRole({RoleType.ADMIN})
    public ResultData delete(@PathVariable Long id) {
        return ResultData.success(productStorageService.delete(id));
    }

    @Operation(summary = "??????")
    @GetMapping("/summary")
    @RequireRole({RoleType.ADMIN, RoleType.WAREHOUSE})
    public ResultData stockSummary() {
        return ResultData.success(productStorageService.stockSummary());
    }
}
