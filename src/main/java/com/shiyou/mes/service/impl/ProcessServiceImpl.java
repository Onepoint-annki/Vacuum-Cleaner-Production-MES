package com.shiyou.mes.service.impl;

import com.shiyou.mes.common.ResultCode;
import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.entity.Process;
import com.shiyou.mes.exception.BusinessException;
import com.shiyou.mes.mapper.ProcessMapper;
import com.shiyou.mes.service.ProcessService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProcessServiceImpl implements ProcessService {
    private final ProcessMapper processMapper;
    public ProcessServiceImpl(ProcessMapper processMapper) { this.processMapper = processMapper; }
    @Override public List<Process> list(PageQuery query) { return processMapper.list(query.getKeyword(), query.getQueryField(), query.offset(), query.limit()); }
    @Override public Process getById(Long id) { return processMapper.getById(id); }
    @Override public boolean save(Process p) { validate(p); if (p.getStatus() == null) p.setStatus(1); if (p.getSortNo() == null) p.setSortNo(0); if (p.getStandardSeconds() == null) p.setStandardSeconds(0); return processMapper.insert(p) > 0; }
    @Override public boolean update(Process p) { if (p == null || p.getId() == null) throw new BusinessException(ResultCode.PARAM_ERROR, "工序ID不能为空"); validate(p); return processMapper.update(p) > 0; }
    @Override public boolean updateStatus(Long id, Integer status) { if (status == null || (status != 0 && status != 1)) throw new BusinessException(ResultCode.PARAM_ERROR, "工序状态只能是启用或停用"); return processMapper.updateStatus(id, status) > 0; }
    @Override public boolean delete(Long id) { return processMapper.delete(id) > 0; }
    private void validate(Process p) { if (p == null) throw new BusinessException(ResultCode.PARAM_ERROR, "工序信息不能为空"); if (p.getProcessCode() == null || p.getProcessCode().isBlank()) throw new BusinessException(ResultCode.PARAM_ERROR, "工序编码不能为空"); if (p.getProcessName() == null || p.getProcessName().isBlank()) throw new BusinessException(ResultCode.PARAM_ERROR, "工序名称不能为空"); if (p.getSortNo() != null && (p.getSortNo() < 0 || p.getSortNo() > 9999)) throw new BusinessException(ResultCode.PARAM_ERROR, "工序顺序必须在0到9999之间"); if (p.getStandardSeconds() != null && (p.getStandardSeconds() < 0 || p.getStandardSeconds() > 86400)) throw new BusinessException(ResultCode.PARAM_ERROR, "标准工时必须在0到86400秒之间"); }
}
