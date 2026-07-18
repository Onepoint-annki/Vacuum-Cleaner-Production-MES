-- MES 角色扩展表（不包含 AI 模块）。表结构与当前业务代码保持一致。
USE vacuum_mes;

CREATE TABLE IF NOT EXISTS mes_production_exception (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键编号',
  work_order_id BIGINT NULL COMMENT '工单编号',
  product_sn VARCHAR(100) NULL COMMENT '产品SN',
  reporter_id BIGINT NOT NULL COMMENT '上报人编号',
  exception_type VARCHAR(100) NOT NULL COMMENT '异常类型',
  severity TINYINT NOT NULL DEFAULT 2 COMMENT '严重程度：1轻微、2一般、3严重',
  status TINYINT NOT NULL DEFAULT 0 COMMENT '处理状态：0待处理、1处理中、2已处理',
  description VARCHAR(500) NOT NULL COMMENT '异常描述',
  handle_result VARCHAR(500) NULL COMMENT '处理结果',
  handler_id BIGINT NULL COMMENT '处理人编号',
  report_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上报时间',
  handle_time DATETIME NULL COMMENT '处理时间',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  KEY idx_pe_reporter (reporter_id),
  KEY idx_pe_work_order (work_order_id),
  KEY idx_pe_product_sn (product_sn),
  KEY idx_pe_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='生产异常记录表';

CREATE TABLE IF NOT EXISTS mes_rework_task (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键编号',
  product_sn VARCHAR(100) NOT NULL COMMENT '产品SN',
  work_order_id BIGINT NULL COMMENT '工单编号',
  quality_check_id BIGINT NULL COMMENT '质检记录编号',
  inspector_id BIGINT NULL COMMENT '质检员/派工人编号',
  operator_id BIGINT NOT NULL COMMENT '操作工编号',
  status TINYINT NOT NULL DEFAULT 0 COMMENT '返工状态：0待返工、1已派工、2返工中、3已完成、4已取消',
  defect_desc VARCHAR(500) NULL COMMENT '缺陷描述',
  rework_requirement VARCHAR(500) NULL COMMENT '返工要求',
  rework_result VARCHAR(500) NULL COMMENT '返工结果',
  assign_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '派工时间',
  finish_time DATETIME NULL COMMENT '返工完成时间',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  KEY idx_rework_quality (quality_check_id),
  KEY idx_rework_operator (operator_id),
  KEY idx_rework_inspector (inspector_id),
  KEY idx_rework_status (status),
  KEY idx_rework_product_sn (product_sn)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='返工任务表';

CREATE TABLE IF NOT EXISTS mes_storage_out (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键编号',
  product_sn VARCHAR(100) NOT NULL COMMENT '产品SN',
  work_order_id BIGINT NULL COMMENT '工单编号',
  operator_id BIGINT NOT NULL COMMENT '出库人员编号',
  out_type TINYINT NOT NULL DEFAULT 1 COMMENT '出库类型：1销售出库、2领用出库、3其他出库',
  receiver VARCHAR(100) NULL COMMENT '接收人',
  remark VARCHAR(500) NULL COMMENT '备注',
  out_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '出库时间',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_storage_out_sn (product_sn),
  KEY idx_storage_out_work_order (work_order_id),
  KEY idx_storage_out_operator (operator_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='成品出库记录表';

CREATE TABLE IF NOT EXISTS mes_inventory_movement (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键编号',
  product_sn VARCHAR(100) NOT NULL COMMENT '产品SN',
  work_order_id BIGINT NULL COMMENT '工单编号',
  location_code VARCHAR(100) NOT NULL COMMENT '库位编号',
  movement_type TINYINT NOT NULL COMMENT '流水类型：1入库、2出库',
  qty INT NOT NULL COMMENT '数量；入库为正数，出库为负数',
  operator_id BIGINT NULL COMMENT '操作人员编号',
  biz_no VARCHAR(100) NOT NULL COMMENT '业务单号',
  remark VARCHAR(500) NULL COMMENT '备注',
  movement_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '流水时间',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  UNIQUE KEY uk_inventory_movement_biz (biz_no),
  KEY idx_inventory_movement_sn (product_sn),
  KEY idx_inventory_movement_work_order (work_order_id),
  KEY idx_inventory_movement_type (movement_type),
  KEY idx_inventory_movement_location (location_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='库存流水表';
