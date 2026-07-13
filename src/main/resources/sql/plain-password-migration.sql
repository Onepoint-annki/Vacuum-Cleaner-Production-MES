-- MES 工号登录与明文密码兼容迁移脚本
-- 适用场景：代码已改为工号登录，但数据库可能残留旧登录标识字段或历史加密密码。

-- 1. 如存在旧登录标识唯一索引，则删除；不存在时不会报错。
SET @drop_old_login_index_sql := (
  SELECT IF(
    COUNT(*) > 0,
    'ALTER TABLE mes_employee DROP INDEX uk_employee_username',
    'SELECT ''旧登录标识唯一索引不存在，跳过'' AS info'
  )
  FROM information_schema.statistics
  WHERE table_schema = DATABASE()
    AND table_name = 'mes_employee'
    AND index_name = 'uk_employee_username'
);
PREPARE stmt FROM @drop_old_login_index_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2. 如存在旧登录标识字段，则删除；不存在时不会报错。
SET @drop_old_login_column_sql := (
  SELECT IF(
    COUNT(*) > 0,
    'ALTER TABLE mes_employee DROP COLUMN username',
    'SELECT ''旧登录标识字段不存在，跳过'' AS info'
  )
  FROM information_schema.columns
  WHERE table_schema = DATABASE()
    AND table_name = 'mes_employee'
    AND column_name = 'username'
);
PREPARE stmt FROM @drop_old_login_column_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 3. 确保工号唯一；已存在唯一索引时不会重复添加。
SET @add_emp_no_index_sql := (
  SELECT IF(
    COUNT(*) = 0,
    'ALTER TABLE mes_employee ADD UNIQUE KEY uk_employee_no (emp_no)',
    'SELECT ''工号唯一索引已存在，跳过'' AS info'
  )
  FROM information_schema.statistics
  WHERE table_schema = DATABASE()
    AND table_name = 'mes_employee'
    AND index_name = 'uk_employee_no'
);
PREPARE stmt FROM @add_emp_no_index_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 4. 当前需求取消密码加密：将历史 SHA-256 密码重置为默认明文密码。
UPDATE mes_employee SET password = 'Mes12345' WHERE password REGEXP '^[0-9a-fA-F]{64}$';

-- 5. 确保默认账号存在。
INSERT IGNORE INTO mes_employee(emp_name, emp_no, password, dept, role, phone, status)
VALUES
  ('系统管理员', 'EMP-ADMIN', 'Mes12345', '管理部', 3, '13800000001', 1),
  ('流水线操作工', 'EMP-OPERATOR', 'Mes12345', '组装车间', 1, '13800000002', 1),
  ('质检人员', 'EMP-QUALITY', 'Mes12345', '质检部', 2, '13800000003', 1),
  ('仓管人员', 'EMP-WAREHOUSE', 'Mes12345', '仓储部', 4, '13800000004', 1);
