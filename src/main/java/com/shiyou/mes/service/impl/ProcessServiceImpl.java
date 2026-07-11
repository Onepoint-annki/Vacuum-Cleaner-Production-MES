package com.shiyou.mes.service.impl;

import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.entity.Process;
import com.shiyou.mes.mapper.ProcessMapper;
import com.shiyou.mes.service.ProcessService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProcessServiceImpl implements ProcessService {
    private final ProcessMapper processMapper;

    public ProcessServiceImpl(ProcessMapper processMapper) {
        this.processMapper = processMapper;
    }

    @Override
    public List<Process> list(PageQuery query) {
        return processMapper.list(query.getKeyword(), query.offset(), query.limit());
    }

    @Override
    public Process getById(Long id) {
        return processMapper.getById(id);
    }

    @Override
    public boolean save(Process process) {
        if (process.getStatus() == null) {
            process.setStatus(1);
        }
        return processMapper.insert(process) > 0;
    }

    @Override
    public boolean update(Process process) {
        return processMapper.update(process) > 0;
    }

    @Override
    public boolean delete(Long id) {
        return processMapper.delete(id) > 0;
    }
}