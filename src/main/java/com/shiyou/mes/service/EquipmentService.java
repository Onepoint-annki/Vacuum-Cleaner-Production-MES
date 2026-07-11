package com.shiyou.mes.service;

import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.entity.Equipment;

import java.util.List;

public interface EquipmentService {
    List<Equipment> list(PageQuery query);

    Equipment getById(Long id);

    boolean save(Equipment equipment);

    boolean update(Equipment equipment);

    boolean updateStatus(Long id, Integer status);

    boolean delete(Long id);
}