package com.shiyou.mes.service;

import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.dto.StorageInRequest;
import com.shiyou.mes.entity.ProductStorage;
import com.shiyou.mes.entity.QualityCheck;

import java.util.List;
import java.util.Map;

public interface ProductStorageService {
    List<ProductStorage> list(PageQuery query, String locationCode);

    ProductStorage getById(Long id);

    List<ProductStorage> availableForOut(PageQuery query);

    List<QualityCheck> pendingIn(PageQuery query);

    boolean storageIn(StorageInRequest request);

    boolean update(ProductStorage storage);

    boolean delete(Long id);

    List<Map<String, Object>> stockSummary();
}