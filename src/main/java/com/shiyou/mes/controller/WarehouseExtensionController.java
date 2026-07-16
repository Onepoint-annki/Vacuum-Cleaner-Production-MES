package com.shiyou.mes.controller;

import com.shiyou.mes.common.ResultData;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.dto.StorageOutRequest;
import com.shiyou.mes.security.RequireRole;
import com.shiyou.mes.security.RoleType;
import com.shiyou.mes.service.WarehouseExtensionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/storage")
public class WarehouseExtensionController {
    private final WarehouseExtensionService service;
    public WarehouseExtensionController(WarehouseExtensionService service) { this.service = service; }

    @PostMapping("/out")
    @RequireRole({RoleType.WAREHOUSE})
    public ResultData storageOut(@RequestBody StorageOutRequest body, HttpServletRequest request) { return ResultData.success(service.storageOut(body, request)); }

    @GetMapping("/out-list")
    @RequireRole({RoleType.WAREHOUSE, RoleType.ADMIN})
    public ResultData outList(PageQuery query) { return ResultData.success(service.outList(query)); }

    @GetMapping("/movements")
    @RequireRole({RoleType.WAREHOUSE, RoleType.ADMIN})
    public ResultData movements(PageQuery query, Integer movementType) { return ResultData.success(service.movements(query, movementType)); }

    @GetMapping("/balance")
    @RequireRole({RoleType.WAREHOUSE, RoleType.ADMIN})
    public ResultData balance(PageQuery query) { return ResultData.success(service.balance(query)); }
}
