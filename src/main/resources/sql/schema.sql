CREATE TABLE IF NOT EXISTS mes_employee (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  emp_name VARCHAR(50) NOT NULL,
  emp_no VARCHAR(50) NOT NULL,
  username VARCHAR(50) NOT NULL,
  password VARCHAR(100) NOT NULL,
  dept VARCHAR(50),
  role TINYINT NOT NULL COMMENT '1 operator, 2 quality, 3 admin, 4 warehouse',
  phone VARCHAR(30),
  status TINYINT NOT NULL DEFAULT 1,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_employee_no (emp_no),
  UNIQUE KEY uk_employee_username (username)
);

INSERT IGNORE INTO mes_employee(emp_name, emp_no, username, password, dept, role, phone, status)
VALUES
  ('系统管理员', 'EMP-ADMIN', 'admin', '177eb25f56ba3acc72c717838008b3cfc332fbce5a9c414dbc6287fa5e12a708', '管理部', 3, '13800000001', 1),
  ('流水线操作工', 'EMP-OPERATOR', 'operator', '248f0766d941f9fbb456666d32443c1ddc4c88e3fce25be2f7cf2444c655b122', '组装车间', 1, '13800000002', 1),
  ('质检人员', 'EMP-QUALITY', 'quality', '8c7beb59f1bdaaecf58c8c0d153421326c05d7245c2ec94321f046b5c756b784', '质检部', 2, '13800000003', 1),
  ('仓管人员', 'EMP-WAREHOUSE', 'warehouse', '77304b04c48279a64709aed77f76ba3b7f1f66207d9611cdd0d6b0a6369266e1', '仓储部', 4, '13800000004', 1);

CREATE TABLE IF NOT EXISTS mes_equipment (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  equipment_code VARCHAR(50) NOT NULL,
  equipment_name VARCHAR(100) NOT NULL,
  workstation VARCHAR(100),
  status TINYINT NOT NULL DEFAULT 0 COMMENT '0 normal, 1 maintenance, 2 fault, 3 disabled',
  last_maintain_time DATETIME,
  remark VARCHAR(255),
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_equipment_code (equipment_code)
);

CREATE TABLE IF NOT EXISTS mes_material (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  material_code VARCHAR(50) NOT NULL,
  material_name VARCHAR(100) NOT NULL,
  unit VARCHAR(20),
  stock_num INT NOT NULL DEFAULT 0,
  safe_stock_num INT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_material_code (material_code)
);

CREATE TABLE IF NOT EXISTS mes_process (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  process_code VARCHAR(50) NOT NULL,
  process_name VARCHAR(100) NOT NULL,
  workstation VARCHAR(100),
  sort_no INT NOT NULL DEFAULT 0,
  standard_seconds INT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_process_code (process_code)
);

CREATE TABLE IF NOT EXISTS mes_work_order (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_no VARCHAR(50) NOT NULL,
  product_model VARCHAR(100) NOT NULL,
  plan_num INT NOT NULL,
  finish_num INT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 0 COMMENT '0 not started, 1 running, 2 finished, 3 cancelled',
  remark VARCHAR(255),
  start_time DATETIME,
  finish_time DATETIME,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_work_order_no (order_no)
);

CREATE TABLE IF NOT EXISTS mes_produce_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  product_sn VARCHAR(80) NOT NULL,
  work_order_id BIGINT NOT NULL,
  process_id BIGINT NOT NULL,
  employee_id BIGINT NOT NULL,
  equipment_id BIGINT,
  status TINYINT NOT NULL DEFAULT 0 COMMENT '0 processing, 1 finished',
  start_time DATETIME,
  end_time DATETIME,
  remark VARCHAR(255),
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_produce_work_order (work_order_id),
  KEY idx_produce_sn (product_sn)
);

CREATE TABLE IF NOT EXISTS mes_quality_check (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  product_sn VARCHAR(80) NOT NULL,
  work_order_id BIGINT NOT NULL,
  inspector_id BIGINT NOT NULL,
  result TINYINT NOT NULL COMMENT '1 pass, 0 fail',
  defect_desc VARCHAR(255),
  check_time DATETIME,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_quality_sn (product_sn),
  KEY idx_quality_work_order (work_order_id)
);

CREATE TABLE IF NOT EXISTS mes_product_storage (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  product_sn VARCHAR(80) NOT NULL,
  work_order_id BIGINT NOT NULL,
  location_code VARCHAR(50) NOT NULL,
  operator_id BIGINT NOT NULL,
  storage_time DATETIME,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_storage_sn (product_sn),
  KEY idx_storage_location (location_code),
  KEY idx_storage_work_order (work_order_id)
);
