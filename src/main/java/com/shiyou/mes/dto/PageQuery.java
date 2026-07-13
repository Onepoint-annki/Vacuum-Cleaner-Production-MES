package com.shiyou.mes.dto;

import lombok.Data;

@Data
public class PageQuery {
    private Integer pageNum = 1;
    private Integer pageSize = 20;
    private String keyword;
    private String queryField = "all";

    public int offset() {
        int safePageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        return (safePageNum - 1) * limit();
    }

    public int limit() {
        int safePageSize = pageSize == null || pageSize < 1 ? 20 : pageSize;
        return Math.min(safePageSize, 200);
    }

    public String safeKeyword() {
        return keyword == null ? "" : keyword.trim();
    }

    public String safeQueryField() {
        return queryField == null || queryField.isBlank() ? "all" : queryField.trim();
    }
}
