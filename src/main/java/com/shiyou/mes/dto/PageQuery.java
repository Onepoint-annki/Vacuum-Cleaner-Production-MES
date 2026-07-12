package com.shiyou.mes.dto;

import lombok.Data;

@Data
public class PageQuery {
    private Integer pageNum = 1;
    private Integer pageSize = 50;
    private String keyword;
    private String queryField;

    public int offset() {
        int safePageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int safePageSize = limit();
        return (safePageNum - 1) * safePageSize;
    }

    public int limit() {
        if (pageSize == null || pageSize < 1) return 50;
        return Math.min(pageSize, 500);
    }
}
