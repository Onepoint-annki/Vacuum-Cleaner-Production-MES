package com.shiyou.mes.dto;

import lombok.Data;

@Data
public class ExceptionHandleRequest {
    private Long id;
    private Integer status;
    private String handleResult;
}
