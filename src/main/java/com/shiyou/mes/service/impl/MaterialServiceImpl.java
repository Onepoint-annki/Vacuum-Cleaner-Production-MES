package com.shiyou.mes.service.impl;

import com.shiyou.mes.common.ResultCode;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.entity.Material;
import com.shiyou.mes.exception.BusinessException;
import com.shiyou.mes.mapper.MaterialMapper;
import com.shiyou.mes.service.MaterialService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MaterialServiceImpl implements MaterialService {
    private final MaterialMapper materialMapper;
    public MaterialServiceImpl(MaterialMapper materialMapper) { this.materialMapper = materialMapper; }
    @Override public List<Material> list(PageQuery query) { return materialMapper.list(query.getKeyword(), query.getQueryField(), query.offset(), query.limit()); }
    @Override public Material getById(Long id) { return materialMapper.getById(id); }
    @Override public boolean save(Material m) { validate(m); if (materialMapper.getByCode(m.getMaterialCode()) != null) throw new BusinessException(ResultCode.BUSINESS_ERROR, "物料编码已重复"); defaults(m); return materialMapper.insert(m) > 0; }
    @Override public boolean update(Material m) { if (m == null || m.getId() == null) throw new BusinessException(ResultCode.PARAM_ERROR, "物料ID不能为空"); validate(m); Material same = materialMapper.getByCode(m.getMaterialCode()); if (same != null && !same.getId().equals(m.getId())) throw new BusinessException(ResultCode.BUSINESS_ERROR, "物料编码已重复"); defaults(m); return materialMapper.update(m) > 0; }
    @Override public boolean delete(Long id) { return materialMapper.delete(id) > 0; }
    private void defaults(Material m) { if (m.getStockNum() == null) m.setStockNum(0); if (m.getSafeStockNum() == null) m.setSafeStockNum(0); if (m.getStatus() == null) m.setStatus(1); }
    private void validate(Material m) { if (m == null) throw new BusinessException(ResultCode.PARAM_ERROR, "物料信息不能为空"); if (blank(m.getMaterialCode())) throw new BusinessException(ResultCode.PARAM_ERROR, "物料编码不能为空"); if (blank(m.getMaterialName())) throw new BusinessException(ResultCode.PARAM_ERROR, "物料名称不能为空"); if (m.getStockNum() != null && (m.getStockNum() < 0 || m.getStockNum() > 100000000)) throw new BusinessException(ResultCode.PARAM_ERROR, "库存数量必须在0到100000000之间"); if (m.getSafeStockNum() != null && (m.getSafeStockNum() < 0 || m.getSafeStockNum() > 100000000)) throw new BusinessException(ResultCode.PARAM_ERROR, "安全库存必须在0到100000000之间"); }
    private boolean blank(String s) { return s == null || s.trim().isEmpty(); }
}
