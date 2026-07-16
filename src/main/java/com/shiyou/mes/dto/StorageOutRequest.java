package com.shiyou.mes.dto;

import lombok.Data;

@Data
public class StorageOutRequest {
    private Long storageId;
    private String productSn;
    private Integer outType;
    private String receiver;
    private String remark;
}
