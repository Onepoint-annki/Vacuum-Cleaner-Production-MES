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
    public ProductStorageServiceImpl(ProductStorageMapper productStorageMapper, QualityCheckMapper qualityCheckMapper) { this.productStorageMapper = productStorageMapper; this.qualityCheckMapper = qualityCheckMapper; }
    @Override public List<ProductStorage> list(PageQuery query, String locationCode) { return productStorageMapper.list(query.getKeyword(), locationCode, query.offset(), query.limit()); }
    @Override public ProductStorage getById(Long id) { ProductStorage s = productStorageMapper.getById(id); if (s == null) throw new BusinessException(ResultCode.NOT_FOUND, "入库记录不存在"); return s; }
    @Override public boolean storageIn(StorageInRequest r) { if (r == null) throw new BusinessException(ResultCode.PARAM_ERROR, "入库信息不能为空"); if (r.getProductSn() == null || r.getProductSn().isBlank()) throw new BusinessException(ResultCode.PARAM_ERROR, "产品SN不能为空"); if (r.getLocationCode() == null || r.getLocationCode().isBlank()) throw new BusinessException(ResultCode.PARAM_ERROR, "库位不能为空"); if (r.getOperatorId() == null) throw new BusinessException(ResultCode.PARAM_ERROR, "入库人员不能为空"); if (productStorageMapper.getByProductSn(r.getProductSn()) != null) throw new BusinessException(ResultCode.BUSINESS_ERROR, "该产品已入库"); QualityCheck q = qualityCheckMapper.getByProductSn(r.getProductSn()); if (q == null) throw new BusinessException(ResultCode.BUSINESS_ERROR, "该产品未质检，不能入库"); if (q.getResult() == null || q.getResult() != 1) throw new BusinessException(ResultCode.BUSINESS_ERROR, "该产品质检不合格，不能入库"); ProductStorage s = new ProductStorage(); s.setProductSn(r.getProductSn()); s.setWorkOrderId(r.getWorkOrderId() == null ? q.getWorkOrderId() : r.getWorkOrderId()); s.setLocationCode(r.getLocationCode()); s.setOperatorId(r.getOperatorId()); return productStorageMapper.insert(s) > 0; }
    @Override public boolean update(ProductStorage s) { if (s.getId() == null || productStorageMapper.getById(s.getId()) == null) throw new BusinessException(ResultCode.NOT_FOUND, "入库记录不存在"); return productStorageMapper.update(s) > 0; }
    @Override public boolean delete(Long id) { if (productStorageMapper.delete(id) <= 0) throw new BusinessException(ResultCode.NOT_FOUND, "入库记录不存在"); return true; }
    @Override public List<Map<String, Object>> stockSummary() { return productStorageMapper.stockSummary(); }
}
