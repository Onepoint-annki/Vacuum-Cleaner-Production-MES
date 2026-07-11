package com.shiyou.mes.service.impl;

import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.entity.Material;
import com.shiyou.mes.mapper.MaterialMapper;
import com.shiyou.mes.service.MaterialService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MaterialServiceImpl implements MaterialService {
    private final MaterialMapper materialMapper;

    public MaterialServiceImpl(MaterialMapper materialMapper) {
        this.materialMapper = materialMapper;
    }

    @Override
    public List<Material> list(PageQuery query) {
        return materialMapper.list(query.getKeyword(), query.offset(), query.limit());
    }

    @Override
    public Material getById(Long id) {
        return materialMapper.getById(id);
    }

    @Override
    public boolean save(Material material) {
        if (material.getStockNum() == null) {
            material.setStockNum(0);
        }
        if (material.getSafeStockNum() == null) {
            material.setSafeStockNum(0);
        }
        if (material.getStatus() == null) {
            material.setStatus(1);
        }
        return materialMapper.insert(material) > 0;
    }

    @Override
    public boolean update(Material material) {
        return materialMapper.update(material) > 0;
    }

    @Override
    public boolean delete(Long id) {
        return materialMapper.delete(id) > 0;
    }
}