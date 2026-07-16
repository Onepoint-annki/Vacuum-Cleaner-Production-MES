package com.shiyou.mes.dto;

import lombok.Data;

@Data
public class QualityCheckRequest {
    private String productSn;
    private Long workOrderId;
    private String orderNo;
    private Long inspectorId;
    private String inspectorEmpNo;
    private Integer result;
    private Integer checkQty;
    private Integer passQty;
    private Integer failQty;
    private String defectDesc;
    /** 检验类型：0-生产初检，1-返工复检 */
    private Integer checkType;
    /** 原始不合格质检记录编号 */
    private Long originalCheckId;
    /** 关联返工任务编号 */
    private Long reworkTaskId;
}
