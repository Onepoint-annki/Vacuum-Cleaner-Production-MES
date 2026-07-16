package com.shiyou.mes.service.impl;

import com.shiyou.mes.common.ResultCode;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.dto.StorageInRequest;
import com.shiyou.mes.entity.Employee;
import com.shiyou.mes.entity.ProductStorage;
import com.shiyou.mes.entity.InventoryMovement;
import com.shiyou.mes.entity.WorkOrder;
import com.shiyou.mes.entity.QualityCheck;
import com.shiyou.mes.exception.BusinessException;
import com.shiyou.mes.mapper.EmployeeMapper;
import com.shiyou.mes.mapper.InventoryMovementMapper;
import com.shiyou.mes.mapper.ProductStorageMapper;
import com.shiyou.mes.mapper.QualityCheckMapper;
import com.shiyou.mes.mapper.WorkOrderMapper;
import com.shiyou.mes.service.ProductStorageService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class ProductStorageServiceImpl implements ProductStorageService {
    private final ProductStorageMapper productStorageMapper;
    private final QualityCheckMapper qualityCheckMapper;
    private final EmployeeMapper employeeMapper;
    private final WorkOrderMapper workOrderMapper;
    private final InventoryMovementMapper inventoryMovementMapper;

    public ProductStorageServiceImpl(ProductStorageMapper productStorageMapper, QualityCheckMapper qualityCheckMapper, EmployeeMapper employeeMapper, WorkOrderMapper workOrderMapper, InventoryMovementMapper inventoryMovementMapper) {
        this.productStorageMapper = productStorageMapper;
        this.qualityCheckMapper = qualityCheckMapper;
        this.employeeMapper = employeeMapper;
        this.workOrderMapper = workOrderMapper;
        this.inventoryMovementMapper = inventoryMovementMapper;
    }

    @Override
    public List<ProductStorage> list(PageQuery query, String locationCode) {
        return productStorageMapper.list(query.safeKeyword(), query.safeQueryField(), locationCode, query.offset(), query.limit());
    }

    @Override
    public ProductStorage getById(Long id) {
        ProductStorage storage = productStorageMapper.getById(id);
        if (storage == null) throw new BusinessException(ResultCode.NOT_FOUND, "入库记录不存在");
        return storage;
    }

    @Override
    @Transactional
    public boolean storageIn(StorageInRequest request) {
        validateStorageIn(request);
        if (productStorageMapper.getByProductSn(request.getProductSn()) != null) throw new BusinessException(ResultCode.BUSINESS_ERROR, "该产品已入库，不能重复入库");
        QualityCheck qualityCheck = qualityCheckMapper.getByProductSn(request.getProductSn());
        if (qualityCheck == null) throw new BusinessException(ResultCode.BUSINESS_ERROR, "该产品尚未质检，不能入库");
        if (qualityCheck.getResult() == null || qualityCheck.getResult() != 1) throw new BusinessException(ResultCode.BUSINESS_ERROR, "该产品质检不合格，不能入库");
        Long workOrderId = resolveWorkOrderId(request, qualityCheck);
        Long operatorId = resolveOperatorId(request);
        ProductStorage storage = new ProductStorage();
        storage.setProductSn(request.getProductSn().trim());
        storage.setWorkOrderId(workOrderId);
        storage.setLocationCode(request.getLocationCode().trim());
        storage.setOperatorId(operatorId);
        try {
            boolean ok = productStorageMapper.insert(storage) > 0;
            if (ok) {
                InventoryMovement movement = new InventoryMovement();
                movement.setProductSn(storage.getProductSn());
                movement.setWorkOrderId(storage.getWorkOrderId());
                movement.setLocationCode(storage.getLocationCode());
                movement.setMovementType(1);
                movement.setQty(1);
                movement.setBizNo("STORAGE_IN:" + storage.getId());
                movement.setOperatorId(storage.getOperatorId());
                movement.setRemark("????");
                if (inventoryMovementMapper.countByBizNo(movement.getBizNo()) == 0) {
                    inventoryMovementMapper.insert(movement);
                }
            }
            return ok;
        }
        catch (DuplicateKeyException e) { throw new BusinessException(ResultCode.BUSINESS_ERROR, "该产品已入库，不能重复入库"); }
    }

    @Override
    public boolean update(ProductStorage storage) {
        if (storage == null || storage.getId() == null || productStorageMapper.getById(storage.getId()) == null) throw new BusinessException(ResultCode.NOT_FOUND, "入库记录不存在");
        if (isBlank(storage.getProductSn())) throw new BusinessException(ResultCode.PARAM_ERROR, "产品SN不能为空");
        if (isBlank(storage.getLocationCode())) throw new BusinessException(ResultCode.PARAM_ERROR, "库位不能为空");
        return productStorageMapper.update(storage) > 0;
    }

    @Override
    public boolean delete(Long id) {
        if (productStorageMapper.delete(id) <= 0) throw new BusinessException(ResultCode.NOT_FOUND, "入库记录不存在");
        return true;
    }

    @Override
    public List<Map<String, Object>> stockSummary() { return productStorageMapper.stockSummary(); }

    private void validateStorageIn(StorageInRequest request) {
        if (request == null) throw new BusinessException(ResultCode.PARAM_ERROR, "入库信息不能为空");
        if (isBlank(request.getProductSn())) throw new BusinessException(ResultCode.PARAM_ERROR, "产品SN不能为空");
        if (isBlank(request.getLocationCode())) throw new BusinessException(ResultCode.PARAM_ERROR, "库位不能为空");
        if (request.getOperatorId() == null) throw new BusinessException(ResultCode.PARAM_ERROR, "入库人员不能为空");
    }

    private Long resolveWorkOrderId(StorageInRequest request, QualityCheck qualityCheck) {
        if (!isBlank(request.getOrderNo())) {
            WorkOrder workOrder = workOrderMapper.getByOrderNo(request.getOrderNo().trim());
            if (workOrder == null) throw new BusinessException(ResultCode.PARAM_ERROR, "工单编号不存在");
            if (!workOrder.getId().equals(qualityCheck.getWorkOrderId())) throw new BusinessException(ResultCode.PARAM_ERROR, "工单编号与产品SN不匹配");
            return workOrder.getId();
        }
        return request.getWorkOrderId() == null ? qualityCheck.getWorkOrderId() : request.getWorkOrderId();
    }

    private Long resolveOperatorId(StorageInRequest request) {
        if (!isBlank(request.getOperatorEmpNo())) {
            Employee employee = employeeMapper.getByEmpNo(request.getOperatorEmpNo().trim());
            if (employee == null) throw new BusinessException(ResultCode.PARAM_ERROR, "入库人员工号不存在");
            if (employee.getStatus() != null && employee.getStatus() == 0) throw new BusinessException(ResultCode.BUSINESS_ERROR, "该账号已被禁用");
            return employee.getId();
        }
        return request.getOperatorId();
    }
    private boolean isBlank(String v) { return v == null || v.trim().isEmpty(); }
}
