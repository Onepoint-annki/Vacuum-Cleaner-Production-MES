package com.shiyou.mes.service.impl;

import com.shiyou.mes.common.ResultCode;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.entity.Equipment;
import com.shiyou.mes.exception.BusinessException;
import com.shiyou.mes.mapper.EquipmentMapper;
import com.shiyou.mes.service.EquipmentService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EquipmentServiceImpl implements EquipmentService {
    private final EquipmentMapper equipmentMapper;

    public EquipmentServiceImpl(EquipmentMapper equipmentMapper) { this.equipmentMapper = equipmentMapper; }

    @Override
    public List<Equipment> list(PageQuery query) { return equipmentMapper.list(query.safeKeyword(), query.safeQueryField(), query.offset(), query.limit()); }

    @Override
    public Equipment getById(Long id) {
        Equipment equipment = equipmentMapper.getById(id);
        if (equipment == null) throw new BusinessException(ResultCode.NOT_FOUND, "设备不存在");
        return equipment;
    }

    @Override
    public boolean save(Equipment equipment) {
        validate(equipment, true);
        if (equipment.getStatus() == null) equipment.setStatus(0);
        try { return equipmentMapper.insert(equipment) > 0; }
        catch (DuplicateKeyException e) { throw new BusinessException(ResultCode.BUSINESS_ERROR, "设备编码已重复"); }
    }

    @Override
    public boolean update(Equipment equipment) {
        validate(equipment, false);
        if (equipment.getId() == null || equipmentMapper.getById(equipment.getId()) == null) throw new BusinessException(ResultCode.NOT_FOUND, "设备不存在");
        try { return equipmentMapper.update(equipment) > 0; }
        catch (DuplicateKeyException e) { throw new BusinessException(ResultCode.BUSINESS_ERROR, "设备编码已重复"); }
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        if (status == null || status < 0 || status > 3) throw new BusinessException(ResultCode.PARAM_ERROR, "设备状态只能为正常、维保、故障或停用");
        if (equipmentMapper.updateStatus(id, status) <= 0) throw new BusinessException(ResultCode.NOT_FOUND, "设备不存在");
        return true;
    }

    @Override
    public boolean delete(Long id) {
        if (equipmentMapper.delete(id) <= 0) throw new BusinessException(ResultCode.NOT_FOUND, "设备不存在");
        return true;
    }

    private void validate(Equipment equipment, boolean create) {
        if (equipment == null) throw new BusinessException(ResultCode.PARAM_ERROR, "设备信息不能为空");
        if (!create && equipment.getId() == null) throw new BusinessException(ResultCode.PARAM_ERROR, "设备ID不能为空");
        if (isBlank(equipment.getEquipmentCode())) throw new BusinessException(ResultCode.PARAM_ERROR, "设备编码不能为空");
        if (isBlank(equipment.getEquipmentName())) throw new BusinessException(ResultCode.PARAM_ERROR, "设备名称不能为空");
        if (equipment.getEquipmentCode().length() > 50) throw new BusinessException(ResultCode.PARAM_ERROR, "设备编码长度不能超过50个字符");
        if (equipment.getStatus() != null && (equipment.getStatus() < 0 || equipment.getStatus() > 3)) throw new BusinessException(ResultCode.PARAM_ERROR, "设备状态值不正确");
    }
    private boolean isBlank(String v) { return v == null || v.trim().isEmpty(); }
}
