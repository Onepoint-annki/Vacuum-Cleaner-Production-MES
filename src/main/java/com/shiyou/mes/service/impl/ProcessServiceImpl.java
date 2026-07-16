package com.shiyou.mes.service.impl;

import com.shiyou.mes.common.ResultCode;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.entity.Process;
import com.shiyou.mes.exception.BusinessException;
import com.shiyou.mes.mapper.ProcessMapper;
import com.shiyou.mes.service.ProcessService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProcessServiceImpl implements ProcessService {
    private final ProcessMapper processMapper;

    public ProcessServiceImpl(ProcessMapper processMapper) { this.processMapper = processMapper; }

    @Override
    public List<Process> list(PageQuery query) { return processMapper.list(query.safeKeyword(), query.safeQueryField(), query.offset(), query.limit()); }

    @Override
    public Process getById(Long id) {
        Process process = processMapper.getById(id);
        if (process == null) throw new BusinessException(ResultCode.NOT_FOUND, "工序不存在");
        return process;
    }

    @Override
    public boolean save(Process process) {
        validate(process, true);
        if (process.getStatus() == null) process.setStatus(1);
        try { return processMapper.insert(process) > 0; }
        catch (DuplicateKeyException e) { throw new BusinessException(ResultCode.BUSINESS_ERROR, "工序编码已重复"); }
    }

    @Override
    public boolean update(Process process) {
        validate(process, false);
        if (process.getId() == null || processMapper.getById(process.getId()) == null) throw new BusinessException(ResultCode.NOT_FOUND, "工序不存在");
        try { return processMapper.update(process) > 0; }
        catch (DuplicateKeyException e) { throw new BusinessException(ResultCode.BUSINESS_ERROR, "工序编码已重复"); }
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) throw new BusinessException(ResultCode.PARAM_ERROR, "工序状态只能为启用或停用");
        if (processMapper.updateStatus(id, status) <= 0) throw new BusinessException(ResultCode.NOT_FOUND, "工序不存在");
        return true;
    }

    @Override
    public boolean delete(Long id) {
        if (processMapper.delete(id) <= 0) throw new BusinessException(ResultCode.NOT_FOUND, "工序不存在");
        return true;
    }

    private void validate(Process process, boolean create) {
        if (process == null) throw new BusinessException(ResultCode.PARAM_ERROR, "工序信息不能为空");
        if (!create && process.getId() == null) throw new BusinessException(ResultCode.PARAM_ERROR, "工序记录不能为空");
        if (isBlank(process.getProcessCode())) throw new BusinessException(ResultCode.PARAM_ERROR, "工序编码不能为空");
        if (isBlank(process.getProcessName())) throw new BusinessException(ResultCode.PARAM_ERROR, "工序名称不能为空");
        if (process.getSortNo() != null && (process.getSortNo() < 0 || process.getSortNo() > 9999)) throw new BusinessException(ResultCode.PARAM_ERROR, "排序号必须在0到9999之间");
        if (process.getStandardSeconds() != null && (process.getStandardSeconds() < 0 || process.getStandardSeconds() > 86400)) throw new BusinessException(ResultCode.PARAM_ERROR, "标准工时必须在0到86400秒之间");
    }
    private boolean isBlank(String v) { return v == null || v.trim().isEmpty(); }
}
