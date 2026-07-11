package com.shiyou.mes.service.impl;

import com.shiyou.mes.common.ResultCode;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.dto.StorageInRequest;
import com.shiyou.mes.entity.ProductStorage;
import com.shiyou.mes.entity.QualityCheck;
import com.shiyou.mes.exception.BusinessException;
import com.shiyou.mes.mapper.ProductStorageMapper;
import com.shiyou.mes.mapper.QualityCheckMapper;
import com.shiyou.mes.service.ProductStorageService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ProductStorageServiceImpl implements ProductStorageService {
    private final ProductStorageMapper productStorageMapper;
    private final QualityCheckMapper qualityCheckMapper;

    public ProductStorageServiceImpl(ProductStorageMapper productStorageMapper, QualityCheckMapper qualityCheckMapper) {
        this.productStorageMapper = productStorageMapper;
        this.qualityCheckMapper = qualityCheckMapper;
    }

    @Override
    public List<ProductStorage> list(PageQuery query, String locationCode) {
        return productStorageMapper.list(query.getKeyword(), locationCode, query.offset(), query.limit());
    }

    @Override
    public ProductStorage getById(Long id) {
        ProductStorage storage = productStorageMapper.getById(id);
        if (storage == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return storage;
    }

    @Override
    public boolean storageIn(StorageInRequest request) {
        if (productStorageMapper.getByProductSn(request.getProductSn()) != null) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR);
        }
        QualityCheck qualityCheck = qualityCheckMapper.getByProductSn(request.getProductSn());
        if (qualityCheck == null || qualityCheck.getResult() == null || qualityCheck.getResult() != 1) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR);
        }
        ProductStorage storage = new ProductStorage();
        storage.setProductSn(request.getProductSn());
        storage.setWorkOrderId(request.getWorkOrderId() == null ? qualityCheck.getWorkOrderId() : request.getWorkOrderId());
        storage.setLocationCode(request.getLocationCode());
        storage.setOperatorId(request.getOperatorId());
        return productStorageMapper.insert(storage) > 0;
    }

    @Override
    public boolean update(ProductStorage storage) {
        if (storage.getId() == null || productStorageMapper.getById(storage.getId()) == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return productStorageMapper.update(storage) > 0;
    }

    @Override
    public boolean delete(Long id) {
        if (productStorageMapper.delete(id) <= 0) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return true;
    }

    @Override
    public List<Map<String, Object>> stockSummary() {
        return productStorageMapper.stockSummary();
    }
}