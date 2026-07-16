package com.shiyou.mes.service;

import com.shiyou.mes.dto.PageQuery;
import com.shiyou.mes.dto.ReworkCreateRequest;
import com.shiyou.mes.dto.ReworkFinishRequest;
import com.shiyou.mes.entity.ReworkTask;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

public interface ReworkTaskService {
    List<ReworkTask> list(PageQuery query, Integer status, HttpServletRequest request);
    boolean create(ReworkCreateRequest requestBody, HttpServletRequest request);
    boolean finish(ReworkFinishRequest requestBody, HttpServletRequest request);
    boolean updateStatus(Long id, Integer status, HttpServletRequest request);
}
