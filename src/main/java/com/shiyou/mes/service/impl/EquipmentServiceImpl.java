package com.shiyou.mes.service.impl;

import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.entity.Equipment;
import com.shiyou.mes.mapper.EquipmentMapper;
import com.shiyou.mes.service.EquipmentService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EquipmentServiceImpl implements EquipmentService {
    private final EquipmentMapper equipmentMapper;

    public EquipmentServiceImpl(EquipmentMapper equipmentMapper) {
        this.equipmentMapper = equipmentMapper;
    }

    @Override
    public List<Equipment> list(PageQuery query) {
        return equipmentMapper.list(query.getKeyword(), query.offset(), query.limit());
    }

    @Override
    public Equipment getById(Long id) {
        return equipmentMapper.getById(id);
    }

    @Override
    public boolean save(Equipment equipment) {
        if (equipment.getStatus() == null) {
            equipment.setStatus(0);
        }
        return equipmentMapper.insert(equipment) > 0;
    }

    @Override
    public boolean update(Equipment equipment) {
        return equipmentMapper.update(equipment) > 0;
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        return equipmentMapper.updateStatus(id, status) > 0;
    }

    @Override
    public boolean delete(Long id) {
        return equipmentMapper.delete(id) > 0;
    }
}