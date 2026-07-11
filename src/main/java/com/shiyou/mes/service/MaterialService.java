package com.shiyou.mes.service;

import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.entity.Material;

import java.util.List;

public interface MaterialService {
    List<Material> list(PageQuery query);

    Material getById(Long id);

    boolean save(Material material);

    boolean update(Material material);

    boolean delete(Long id);
}