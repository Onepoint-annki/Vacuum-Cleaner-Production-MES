-- If you have already created tables with the old schema.sql, run this script once.
-- It adds login fields to mes_employee and inserts demo accounts.

ALTER TABLE mes_employee ADD COLUMN username VARCHAR(50) NULL AFTER emp_no;
ALTER TABLE mes_employee ADD COLUMN password VARCHAR(100) NULL AFTER username;

UPDATE mes_employee
SET username = emp_no
WHERE username IS NULL OR username = '';

UPDATE mes_employee
SET password = '177eb25f56ba3acc72c717838008b3cfc332fbce5a9c414dbc6287fa5e12a708'
WHERE password IS NULL OR password = '';

ALTER TABLE mes_employee MODIFY username VARCHAR(50) NOT NULL;
ALTER TABLE mes_employee MODIFY password VARCHAR(100) NOT NULL;
ALTER TABLE mes_employee ADD UNIQUE KEY uk_employee_username (username);

INSERT IGNORE INTO mes_employee(emp_name, emp_no, username, password, dept, role, phone, status)
VALUES
  ('系统管理员', 'EMP-ADMIN', 'admin', '177eb25f56ba3acc72c717838008b3cfc332fbce5a9c414dbc6287fa5e12a708', '管理部', 3, '13800000001', 1),
  ('流水线操作工', 'EMP-OPERATOR', 'operator', '248f0766d941f9fbb456666d32443c1ddc4c88e3fce25be2f7cf2444c655b122', '组装车间', 1, '13800000002', 1),
  ('质检人员', 'EMP-QUALITY', 'quality', '8c7beb59f1bdaaecf58c8c0d153421326c05d7245c2ec94321f046b5c756b784', '质检部', 2, '13800000003', 1),
  ('仓管人员', 'EMP-WAREHOUSE', 'warehouse', '77304b04c48279a64709aed77f76ba3b7f1f66207d9611cdd0d6b0a6369266e1', '仓储部', 4, '13800000004', 1);
