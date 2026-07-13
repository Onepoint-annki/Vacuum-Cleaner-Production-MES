package com.shiyou.mes.service;

import com.shiyou.mes.dto.DashboardSummary;
import com.shiyou.mes.dto.DashboardDetailResponse;

import java.time.LocalDate;

public interface DashboardService {
    DashboardSummary summary();
    DashboardDetailResponse detail(String type, LocalDate startDate, LocalDate endDate);
}