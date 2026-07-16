-- 支持返工后复检：扩展质检记录表，关联原始不合格记录与返工任务。
-- 执行库：vacuum_mes
USE vacuum_mes;

SET @add_check_type_sql := (
  SELECT IF(
    COUNT(*) = 0,
    'ALTER TABLE mes_quality_check ADD COLUMN check_type TINYINT NOT NULL DEFAULT 0 COMMENT ''检验类型：0生产初检，1返工复检'' AFTER defect_desc',
    'SELECT ''mes_quality_check.check_type already exists'' AS info'
  )
  FROM information_schema.columns
  WHERE table_schema = DATABASE()
    AND table_name = 'mes_quality_check'
    AND column_name = 'check_type'
);
PREPARE stmt FROM @add_check_type_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_original_check_sql := (
  SELECT IF(
    COUNT(*) = 0,
    'ALTER TABLE mes_quality_check ADD COLUMN original_check_id BIGINT NULL COMMENT ''原始不合格质检记录编号'' AFTER check_type',
    'SELECT ''mes_quality_check.original_check_id already exists'' AS info'
  )
  FROM information_schema.columns
  WHERE table_schema = DATABASE()
    AND table_name = 'mes_quality_check'
    AND column_name = 'original_check_id'
);
PREPARE stmt FROM @add_original_check_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_rework_task_sql := (
  SELECT IF(
    COUNT(*) = 0,
    'ALTER TABLE mes_quality_check ADD COLUMN rework_task_id BIGINT NULL COMMENT ''关联返工任务编号'' AFTER original_check_id',
    'SELECT ''mes_quality_check.rework_task_id already exists'' AS info'
  )
  FROM information_schema.columns
  WHERE table_schema = DATABASE()
    AND table_name = 'mes_quality_check'
    AND column_name = 'rework_task_id'
);
PREPARE stmt FROM @add_rework_task_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

UPDATE mes_quality_check SET check_type = 0 WHERE check_type IS NULL;


-- 原始版本中 mes_quality_check.product_sn 存在唯一索引 uk_quality_sn，
-- 但返工复检需要同一产品 SN 同时保留“初检记录”和“复检记录”。
-- 因此删除单列唯一索引，改为普通查询索引；初检防重由后端按 check_type=0 校验，复检防重由 uk_quality_rework_task 控制。
SET @drop_quality_sn_unique_sql := (
  SELECT IF(
    COUNT(*) > 0,
    'ALTER TABLE mes_quality_check DROP INDEX uk_quality_sn',
    'SELECT ''uk_quality_sn not exists'' AS info'
  )
  FROM information_schema.statistics
  WHERE table_schema = DATABASE()
    AND table_name = 'mes_quality_check'
    AND index_name = 'uk_quality_sn'
    AND non_unique = 0
);
PREPARE stmt FROM @drop_quality_sn_unique_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_quality_sn_idx_sql := (
  SELECT IF(
    COUNT(*) = 0,
    'ALTER TABLE mes_quality_check ADD KEY idx_quality_sn (product_sn)',
    'SELECT ''idx_quality_sn already exists'' AS info'
  )
  FROM information_schema.statistics
  WHERE table_schema = DATABASE()
    AND table_name = 'mes_quality_check'
    AND index_name = 'idx_quality_sn'
);
PREPARE stmt FROM @add_quality_sn_idx_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_rework_unique_sql := (
  SELECT IF(
    COUNT(*) = 0,
    'ALTER TABLE mes_quality_check ADD UNIQUE KEY uk_quality_rework_task (rework_task_id)',
    'SELECT ''uk_quality_rework_task already exists'' AS info'
  )
  FROM information_schema.statistics
  WHERE table_schema = DATABASE()
    AND table_name = 'mes_quality_check'
    AND index_name = 'uk_quality_rework_task'
);
PREPARE stmt FROM @add_rework_unique_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_original_idx_sql := (
  SELECT IF(
    COUNT(*) = 0,
    'ALTER TABLE mes_quality_check ADD KEY idx_quality_original_check (original_check_id)',
    'SELECT ''idx_quality_original_check already exists'' AS info'
  )
  FROM information_schema.statistics
  WHERE table_schema = DATABASE()
    AND table_name = 'mes_quality_check'
    AND index_name = 'idx_quality_original_check'
);
PREPARE stmt FROM @add_original_idx_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
