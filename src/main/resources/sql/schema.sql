CREATE DATABASE IF NOT EXISTS vacuum_mes DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE vacuum_mes;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS mes_employee (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  emp_name VARCHAR(50) NOT NULL COMMENT '姓名',
  emp_no VARCHAR(50) NOT NULL COMMENT '工号',
  password VARCHAR(100) NOT NULL COMMENT '明文密码',
  dept VARCHAR(50) COMMENT '部门',
  role TINYINT NOT NULL COMMENT '1操作工,2质检员,3管理员,4仓管员',
  phone VARCHAR(30) COMMENT '手机号',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '0禁用,1启用',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_employee_no (emp_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 员工登录统一使用工号；如历史库残留旧登录标识字段，请执行 plain-password-migration.sql 做兼容迁移。


INSERT IGNORE INTO mes_employee(emp_name, emp_no, password, dept, role, phone, status)
VALUES
  ('系统管理员', 'EMP-ADMIN', 'Mes12345', '管理部', 3, '13800000001', 1),
  ('流水线操作工', 'EMP-OPERATOR', 'Mes12345', '组装车间', 1, '13800000002', 1),
  ('质检人员', 'EMP-QUALITY', 'Mes12345', '质检部', 2, '13800000003', 1),
  ('仓管人员', 'EMP-WAREHOUSE', 'Mes12345', '仓储部', 4, '13800000004', 1);

CREATE TABLE IF NOT EXISTS mes_equipment (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  equipment_code VARCHAR(50) NOT NULL COMMENT '设备编码',
  equipment_name VARCHAR(100) NOT NULL COMMENT '设备名称',
  workstation VARCHAR(100) COMMENT '工位',
  status TINYINT NOT NULL DEFAULT 0 COMMENT '0正常,1维保,2故障,3停用',
  last_maintain_time DATETIME COMMENT '上次维保时间',
  remark VARCHAR(255) COMMENT '备注',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_equipment_code (equipment_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS mes_material (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  material_code VARCHAR(50) NOT NULL COMMENT '物料编码',
  material_name VARCHAR(100) NOT NULL COMMENT '物料名称',
  unit VARCHAR(20) COMMENT '单位',
  stock_num INT NOT NULL DEFAULT 0 COMMENT '库存数量',
  safe_stock_num INT NOT NULL DEFAULT 0 COMMENT '安全库存',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '0停用,1启用',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_material_code (material_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS mes_process (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  process_code VARCHAR(50) NOT NULL COMMENT '工序编码',
  process_name VARCHAR(100) NOT NULL COMMENT '工序名称',
  workstation VARCHAR(100) COMMENT '工位',
  sort_no INT NOT NULL DEFAULT 0 COMMENT '排序号',
  standard_seconds INT NOT NULL DEFAULT 0 COMMENT '标准工时秒',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '0停用,1启用',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_process_code (process_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS mes_work_order (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_no VARCHAR(50) NOT NULL COMMENT '工单编号',
  product_model VARCHAR(100) NOT NULL COMMENT '产品型号',
  plan_num INT NOT NULL COMMENT '计划数量',
  finish_num INT NOT NULL DEFAULT 0 COMMENT '完成数量',
  status TINYINT NOT NULL DEFAULT 0 COMMENT '0未开工,1生产中,2已完工,3已取消',
  remark VARCHAR(255) COMMENT '备注',
  start_time DATETIME COMMENT '开工时间',
  finish_time DATETIME COMMENT '完工时间',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_work_order_no (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS mes_produce_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  product_sn VARCHAR(80) NOT NULL COMMENT '产品SN',
  work_order_id BIGINT NOT NULL COMMENT '工单ID',
  process_id BIGINT NOT NULL COMMENT '工序ID',
  employee_id BIGINT NOT NULL COMMENT '员工ID',
  equipment_id BIGINT COMMENT '设备ID',
  status TINYINT NOT NULL DEFAULT 0 COMMENT '0生产中,1已完成',
  start_time DATETIME,
  end_time DATETIME,
  remark VARCHAR(255),
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_produce_work_order (work_order_id),
  KEY idx_produce_sn (product_sn)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS mes_quality_check (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  product_sn VARCHAR(80) NOT NULL COMMENT '产品SN',
  work_order_id BIGINT NOT NULL COMMENT '工单ID',
  inspector_id BIGINT NOT NULL COMMENT '质检员ID',
  result TINYINT NOT NULL COMMENT '1合格,0不合格',
  check_qty INT NOT NULL DEFAULT 1 COMMENT '检验数量',
  pass_qty INT NOT NULL DEFAULT 0 COMMENT '合格数量',
  fail_qty INT NOT NULL DEFAULT 0 COMMENT '不合格数量',
  defect_desc VARCHAR(255) COMMENT '缺陷描述',
  check_type TINYINT NOT NULL DEFAULT 0 COMMENT '检验类型：0生产初检，1返工复检',
  original_check_id BIGINT NULL COMMENT '原始不合格质检记录ID',
  rework_task_id BIGINT NULL COMMENT '关联返工任务ID',
  check_time DATETIME,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_quality_sn (product_sn),
  KEY idx_quality_work_order (work_order_id),
  KEY idx_quality_original_check (original_check_id),
  UNIQUE KEY uk_quality_rework_task (rework_task_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS mes_product_storage (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  product_sn VARCHAR(80) NOT NULL COMMENT '产品SN',
  work_order_id BIGINT NOT NULL COMMENT '工单ID',
  location_code VARCHAR(50) NOT NULL COMMENT '库位编码',
  operator_id BIGINT NOT NULL COMMENT '入库人员ID',
  storage_time DATETIME,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_storage_sn (product_sn),
  KEY idx_storage_location (location_code),
  KEY idx_storage_work_order (work_order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 已有加密密码兼容：当前需求改为明文密码，默认账号统一设置为 Mes12345。
UPDATE mes_employee SET password = 'Mes12345' WHERE password REGEXP '^[0-9a-fA-F]{64}$';
