package com.shiyou.mes.service;

import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.entity.Process;

import java.util.List;

public interface ProcessService {
    List<Process> list(PageQuery query);
    Process getById(Long id);
    boolean save(Process process);
    boolean update(Process process);
    boolean updateStatus(Long id, Integer status);
    boolean delete(Long id);
}
