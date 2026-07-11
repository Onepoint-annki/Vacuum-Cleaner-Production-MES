package com.shiyou.mes.dto;

import lombok.Data;

@Data
public class WorkOrderCreateRequest {
    private String orderNo;
    private String productModel;
    private Integer planNum;
    private String remark;
}