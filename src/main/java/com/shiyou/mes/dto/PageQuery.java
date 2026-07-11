package com.shiyou.mes.dto;

import lombok.Data;

@Data
public class PageQuery {
    private Integer pageNum = 1;
    private Integer pageSize = 20;
    private String keyword;

    public int offset() {
        int safePageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int safePageSize = pageSize == null || pageSize < 1 ? 20 : pageSize;
        return (safePageNum - 1) * safePageSize;
    }

    public int limit() {
        return pageSize == null || pageSize < 1 ? 20 : pageSize;
    }
}