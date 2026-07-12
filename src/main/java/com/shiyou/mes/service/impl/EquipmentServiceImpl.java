package com.shiyou.mes.service.impl;

import com.shiyou.mes.common.ResultCode;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.entity.Equipment;
import com.shiyou.mes.exception.BusinessException;
import com.shiyou.mes.mapper.EquipmentMapper;
import com.shiyou.mes.service.EquipmentService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EquipmentServiceImpl implements EquipmentService {
    private final EquipmentMapper equipmentMapper;
    public EquipmentServiceImpl(EquipmentMapper equipmentMapper) { this.equipmentMapper = equipmentMapper; }
    @Override public List<Equipment> list(PageQuery query) { return equipmentMapper.list(query.getKeyword(), query.getQueryField(), query.offset(), query.limit()); }
    @Override public Equipment getById(Long id) { return equipmentMapper.getById(id); }
    @Override public boolean save(Equipment e) { validate(e); if (equipmentMapper.getByCode(e.getEquipmentCode()) != null) throw new BusinessException(ResultCode.BUSINESS_ERROR, "设备编码已重复"); if (e.getStatus() == null) e.setStatus(0); return equipmentMapper.insert(e) > 0; }
    @Override public boolean update(Equipment e) { if (e == null || e.getId() == null) throw new BusinessException(ResultCode.PARAM_ERROR, "设备ID不能为空"); validate(e); Equipment same = equipmentMapper.getByCode(e.getEquipmentCode()); if (same != null && !same.getId().equals(e.getId())) throw new BusinessException(ResultCode.BUSINESS_ERROR, "设备编码已重复"); return equipmentMapper.update(e) > 0; }
    @Override public boolean updateStatus(Long id, Integer status) { if (status == null || status < 0 || status > 3) throw new BusinessException(ResultCode.PARAM_ERROR, "设备状态不正确"); return equipmentMapper.updateStatus(id, status) > 0; }
    @Override public boolean delete(Long id) { return equipmentMapper.delete(id) > 0; }
    private void validate(Equipment e) { if (e == null) throw new BusinessException(ResultCode.PARAM_ERROR, "设备信息不能为空"); if (blank(e.getEquipmentCode())) throw new BusinessException(ResultCode.PARAM_ERROR, "设备编码不能为空"); if (blank(e.getEquipmentName())) throw new BusinessException(ResultCode.PARAM_ERROR, "设备名称不能为空"); }
    private boolean blank(String s) { return s == null || s.trim().isEmpty(); }
}
