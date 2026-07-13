-- MES 中文乱码/问号修复：统一数据库、连接和表字符集为 utf8mb4。
-- 注意：如果某些数据已经被错误写成实际的问号（?），字符集只能防止继续损坏，已损坏数据需要从备份或原始来源恢复。

ALTER DATABASE vacuum_mes CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE vacuum_mes;
SET NAMES utf8mb4;

ALTER TABLE mes_employee CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE mes_equipment CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE mes_material CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE mes_process CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE mes_work_order CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE mes_produce_record CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE mes_quality_check CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE mes_product_storage CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 核对当前库表字符集
SELECT DEFAULT_CHARACTER_SET_NAME, DEFAULT_COLLATION_NAME
FROM information_schema.SCHEMATA
WHERE SCHEMA_NAME = 'vacuum_mes';

SELECT TABLE_NAME, TABLE_COLLATION
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = 'vacuum_mes'
ORDER BY TABLE_NAME;
