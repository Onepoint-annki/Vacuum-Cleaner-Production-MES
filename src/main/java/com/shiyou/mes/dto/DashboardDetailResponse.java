package com.shiyou.mes.dto;

import lombok.Data;
import java.util.Map;

@Data
public class DashboardDetailResponse {
    private String type;
    private String title;
    private String description;
    private Map<String, Object> filters;
    private Object records;
}
