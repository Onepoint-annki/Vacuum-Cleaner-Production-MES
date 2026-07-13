package com.shiyou.mes.service.impl;

import com.shiyou.mes.common.ResultCode;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.entity.Material;
import com.shiyou.mes.exception.BusinessException;
import com.shiyou.mes.mapper.MaterialMapper;
import com.shiyou.mes.service.MaterialService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MaterialServiceImpl implements MaterialService {
    private static final int MAX_NUM = 999_999_999;
    private final MaterialMapper materialMapper;

    public MaterialServiceImpl(MaterialMapper materialMapper) { this.materialMapper = materialMapper; }

    @Override
    public List<Material> list(PageQuery query) { return materialMapper.list(query.safeKeyword(), query.safeQueryField(), query.offset(), query.limit()); }

    @Override
    public Material getById(Long id) {
        Material material = materialMapper.getById(id);
        if (material == null) throw new BusinessException(ResultCode.NOT_FOUND, "物料不存在");
        return material;
    }

    @Override
    public boolean save(Material material) {
        validate(material, true);
        if (material.getStockNum() == null) material.setStockNum(0);
        if (material.getSafeStockNum() == null) material.setSafeStockNum(0);
        if (material.getStatus() == null) material.setStatus(1);
        try { return materialMapper.insert(material) > 0; }
        catch (DuplicateKeyException e) { throw new BusinessException(ResultCode.BUSINESS_ERROR, "物料编码已重复"); }
    }

    @Override
    public boolean update(Material material) {
        validate(material, false);
        if (material.getId() == null || materialMapper.getById(material.getId()) == null) throw new BusinessException(ResultCode.NOT_FOUND, "物料不存在");
        try { return materialMapper.update(material) > 0; }
        catch (DuplicateKeyException e) { throw new BusinessException(ResultCode.BUSINESS_ERROR, "物料编码已重复"); }
    }

    @Override
    public boolean delete(Long id) {
        if (materialMapper.delete(id) <= 0) throw new BusinessException(ResultCode.NOT_FOUND, "物料不存在");
        return true;
    }

    private void validate(Material material, boolean create) {
        if (material == null) throw new BusinessException(ResultCode.PARAM_ERROR, "物料信息不能为空");
        if (!create && material.getId() == null) throw new BusinessException(ResultCode.PARAM_ERROR, "物料ID不能为空");
        if (isBlank(material.getMaterialCode())) throw new BusinessException(ResultCode.PARAM_ERROR, "物料编码不能为空");
        if (isBlank(material.getMaterialName())) throw new BusinessException(ResultCode.PARAM_ERROR, "物料名称不能为空");
        checkRange(material.getStockNum(), "库存数量");
        checkRange(material.getSafeStockNum(), "安全库存");
    }
    private void checkRange(Integer value, String field) {
        if (value != null && (value < 0 || value > MAX_NUM)) throw new BusinessException(ResultCode.PARAM_ERROR, field + "必须在0到" + MAX_NUM + "之间");
    }
    private boolean isBlank(String v) { return v == null || v.trim().isEmpty(); }
}
