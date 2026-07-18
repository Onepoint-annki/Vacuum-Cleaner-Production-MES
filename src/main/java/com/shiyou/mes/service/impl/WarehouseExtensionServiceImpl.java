package com.shiyou.mes.service.impl;

import com.shiyou.mes.common.ResultCode;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.dto.StorageOutRequest;
import com.shiyou.mes.entity.InventoryMovement;
import com.shiyou.mes.entity.ProductStorage;
import com.shiyou.mes.entity.StorageOut;
import com.shiyou.mes.exception.BusinessException;
import com.shiyou.mes.mapper.InventoryMovementMapper;
import com.shiyou.mes.mapper.ProductStorageMapper;
import com.shiyou.mes.mapper.StorageOutMapper;
import com.shiyou.mes.security.RoleContext;
import com.shiyou.mes.service.WarehouseExtensionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;

@Service
public class WarehouseExtensionServiceImpl implements WarehouseExtensionService {
    private final StorageOutMapper outMapper; private final ProductStorageMapper storageMapper; private final InventoryMovementMapper movementMapper;
    public WarehouseExtensionServiceImpl(StorageOutMapper outMapper, ProductStorageMapper storageMapper, InventoryMovementMapper movementMapper) { this.outMapper = outMapper; this.storageMapper = storageMapper; this.movementMapper = movementMapper; }

    @Override
    @Transactional
    public boolean storageOut(StorageOutRequest rb, HttpServletRequest request) {
        if (rb == null || rb.getStorageId() == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请选择库存记录");
        }
        ProductStorage storage = storageMapper.getById(rb.getStorageId());
        if (storage == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "入库记录不存在");
        }
        if (!blank(rb.getProductSn()) && !storage.getProductSn().equals(rb.getProductSn().trim())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "所选库存记录与产品SN不一致");
        }
        if (outMapper.getByStorageId(storage.getId()) != null || outMapper.getByProductSn(storage.getProductSn()) != null) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "该产品已出库，不能重复出库");
        }

        StorageOut out = new StorageOut();
        out.setStorageId(storage.getId());
        out.setProductSn(storage.getProductSn());
        out.setWorkOrderId(storage.getWorkOrderId());
        out.setLocationCode(storage.getLocationCode());
        out.setOperatorId(RoleContext.getEmployeeId(request));
        out.setOutType(rb.getOutType() == null ? 1 : rb.getOutType());
        out.setReceiver(trim(rb.getReceiver()));
        out.setRemark(trim(rb.getRemark()));
        try {
            if (outMapper.insert(out) <= 0) return false;
        } catch (DuplicateKeyException e) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "该产品已出库，不能重复出库");
        }

        InventoryMovement mv = new InventoryMovement();
        mv.setProductSn(out.getProductSn());
        mv.setWorkOrderId(out.getWorkOrderId());
        mv.setLocationCode(out.getLocationCode());
        mv.setMovementType(2);
        mv.setQty(-1);
        mv.setBizNo("STORAGE_OUT:" + out.getId());
        mv.setOperatorId(out.getOperatorId());
        mv.setRemark("成品出库");
        movementMapper.insert(mv);
        return true;
    }
    @Override public List<StorageOut> outList(PageQuery query) { return outMapper.list(query.safeKeyword(), query.offset(), query.limit()); }
    @Override public List<InventoryMovement> movements(PageQuery query, Integer movementType) { return movementMapper.list(query.safeKeyword(), movementType, query.offset(), query.limit()); }
    @Override public List<Map<String, Object>> balance(PageQuery query) { return movementMapper.balance(query.safeKeyword(), query.offset(), query.limit()); }
    private boolean blank(String s){ return s == null || s.trim().isEmpty(); } private String trim(String s){ return s == null ? null : s.trim(); }
}
