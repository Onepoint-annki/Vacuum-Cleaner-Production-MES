-- MES role extension tables without AI module. Table definitions aligned with current database exports.
USE vacuum_mes;

CREATE TABLE IF NOT EXISTS mes_production_exception (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '??ID',
  work_order_id BIGINT NULL COMMENT '??ID',
  product_sn VARCHAR(100) NULL COMMENT '??SN',
  reporter_id BIGINT NOT NULL COMMENT '???ID',
  exception_type VARCHAR(100) NOT NULL COMMENT '????',
  severity TINYINT NOT NULL DEFAULT 2 COMMENT '?????1??2??3?',
  status TINYINT NOT NULL DEFAULT 0 COMMENT '?????0????1????2???',
  description VARCHAR(500) NOT NULL COMMENT '????',
  handle_result VARCHAR(500) NULL COMMENT '????',
  handler_id BIGINT NULL COMMENT '???ID',
  report_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '????',
  handle_time DATETIME NULL COMMENT '????',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '????',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '????',
  KEY idx_pe_reporter (reporter_id),
  KEY idx_pe_work_order (work_order_id),
  KEY idx_pe_product_sn (product_sn),
  KEY idx_pe_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='???????';

CREATE TABLE IF NOT EXISTS mes_rework_task (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '??ID',
  product_sn VARCHAR(100) NOT NULL COMMENT '??SN',
  work_order_id BIGINT NULL COMMENT '??ID',
  quality_check_id BIGINT NULL COMMENT '????ID',
  inspector_id BIGINT NULL COMMENT '???/???ID',
  operator_id BIGINT NOT NULL COMMENT '?????ID',
  status TINYINT NOT NULL DEFAULT 0 COMMENT '?????0????1????2???????3?????4???',
  defect_desc VARCHAR(500) NULL COMMENT '????',
  rework_requirement VARCHAR(500) NULL COMMENT '????',
  rework_result VARCHAR(500) NULL COMMENT '????',
  assign_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '????',
  finish_time DATETIME NULL COMMENT '??????',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '????',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '????',
  KEY idx_rework_quality (quality_check_id),
  KEY idx_rework_operator (operator_id),
  KEY idx_rework_inspector (inspector_id),
  KEY idx_rework_status (status),
  KEY idx_rework_product_sn (product_sn)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='?????';

CREATE TABLE IF NOT EXISTS mes_storage_out (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '??ID',
  product_sn VARCHAR(100) NOT NULL COMMENT '??SN',
  work_order_id BIGINT NULL COMMENT '??ID',
  operator_id BIGINT NOT NULL COMMENT '?????ID',
  out_type TINYINT NOT NULL DEFAULT 1 COMMENT '?????1?????2?????3????',
  receiver VARCHAR(100) NULL COMMENT '???',
  remark VARCHAR(500) NULL COMMENT '??',
  out_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '????',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '????',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '????',
  UNIQUE KEY uk_storage_out_sn (product_sn),
  KEY idx_storage_out_work_order (work_order_id),
  KEY idx_storage_out_operator (operator_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='???????';

CREATE TABLE IF NOT EXISTS mes_inventory_movement (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '??ID',
  product_sn VARCHAR(100) NOT NULL COMMENT '??SN',
  work_order_id BIGINT NULL COMMENT '??ID',
  location_code VARCHAR(100) NOT NULL COMMENT '????',
  movement_type TINYINT NOT NULL COMMENT '?????1???2??',
  qty INT NOT NULL COMMENT '????????????????',
  operator_id BIGINT NULL COMMENT '???ID',
  biz_no VARCHAR(100) NOT NULL COMMENT '?????',
  remark VARCHAR(500) NULL COMMENT '??',
  movement_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '????',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '????',
  UNIQUE KEY uk_inventory_movement_biz (biz_no),
  KEY idx_inventory_movement_sn (product_sn),
  KEY idx_inventory_movement_work_order (work_order_id),
  KEY idx_inventory_movement_type (movement_type),
  KEY idx_inventory_movement_location (location_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='?????';
