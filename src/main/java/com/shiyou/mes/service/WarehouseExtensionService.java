package com.shiyou.mes.service;

import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.dto.StorageOutRequest;
import com.shiyou.mes.entity.InventoryMovement;
import com.shiyou.mes.entity.StorageOut;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

public interface WarehouseExtensionService {
    boolean storageOut(StorageOutRequest requestBody, HttpServletRequest request);
    List<StorageOut> outList(PageQuery query);
    List<InventoryMovement> movements(PageQuery query, Integer movementType);
    List<Map<String, Object>> balance(PageQuery query);
}
