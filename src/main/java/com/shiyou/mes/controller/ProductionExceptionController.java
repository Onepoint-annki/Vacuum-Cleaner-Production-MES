package com.shiyou.mes.controller;

import com.shiyou.mes.common.ResultData;
import com.shiyou.mes.dto.ExceptionHandleRequest;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.dto.ProductionExceptionRequest;
import com.shiyou.mes.security.RequireRole;
import com.shiyou.mes.security.RoleType;
import com.shiyou.mes.service.ProductionExceptionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/production-exception")
public class ProductionExceptionController {
    private final ProductionExceptionService service;
    public ProductionExceptionController(ProductionExceptionService service) { this.service = service; }

    @GetMapping("/list")
    @RequireRole({RoleType.OPERATOR, RoleType.ADMIN})
    public ResultData list(PageQuery query, Integer status, HttpServletRequest request) { return ResultData.success(service.list(query, status, request)); }

    @GetMapping("/{id:\\d+}")
    @RequireRole({RoleType.OPERATOR, RoleType.ADMIN})
    public ResultData detail(@PathVariable Long id) { return ResultData.success(service.getById(id)); }

    @GetMapping("/report-work-orders")
    @RequireRole({RoleType.OPERATOR, RoleType.ADMIN})
    public ResultData reportWorkOrders() { return ResultData.success(service.listReportableWorkOrders()); }

    @GetMapping("/product-sn-options")
    @RequireRole({RoleType.OPERATOR, RoleType.ADMIN})
    public ResultData productSnOptions(Long workOrderId) { return ResultData.success(service.listProductSnOptions(workOrderId)); }
    @PostMapping("/report")
    @RequireRole({RoleType.OPERATOR})
    public ResultData report(@RequestBody ProductionExceptionRequest body, HttpServletRequest request) { return ResultData.success(service.report(body, request)); }

    @PutMapping
    @RequireRole({RoleType.ADMIN})
    public ResultData update(@RequestBody ProductionExceptionRequest body) { return ResultData.success(service.update(body)); }

    @DeleteMapping("/{id:\\d+}")
    @RequireRole({RoleType.ADMIN})
    public ResultData delete(@PathVariable Long id) { return ResultData.success(service.delete(id)); }

    @PutMapping("/handle")
    @RequireRole({RoleType.ADMIN})
    public ResultData handle(@RequestBody ExceptionHandleRequest body, HttpServletRequest request) { return ResultData.success(service.handle(body, request)); }
}
