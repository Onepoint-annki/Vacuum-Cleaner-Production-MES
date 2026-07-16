-- Fix mes_quality_check columns required by QualityCheckMapper.
-- Fixes: java.sql.SQLSyntaxErrorException: Unknown column 'qc.check_type' in 'field list'
-- Target database: vacuum_mes
USE vacuum_mes;

SET @add_check_qty_sql := (
  SELECT IF(
    COUNT(*) = 0,
    'ALTER TABLE mes_quality_check ADD COLUMN check_qty INT NOT NULL DEFAULT 1 COMMENT ''Check quantity'' AFTER result',
    'SELECT ''mes_quality_check.check_qty already exists'' AS info'
  )
  FROM information_schema.columns
  WHERE table_schema = DATABASE() AND table_name = 'mes_quality_check' AND column_name = 'check_qty'
);
PREPARE stmt FROM @add_check_qty_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_pass_qty_sql := (
  SELECT IF(
    COUNT(*) = 0,
    'ALTER TABLE mes_quality_check ADD COLUMN pass_qty INT NOT NULL DEFAULT 0 COMMENT ''Pass quantity'' AFTER check_qty',
    'SELECT ''mes_quality_check.pass_qty already exists'' AS info'
  )
  FROM information_schema.columns
  WHERE table_schema = DATABASE() AND table_name = 'mes_quality_check' AND column_name = 'pass_qty'
);
PREPARE stmt FROM @add_pass_qty_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_fail_qty_sql := (
  SELECT IF(
    COUNT(*) = 0,
    'ALTER TABLE mes_quality_check ADD COLUMN fail_qty INT NOT NULL DEFAULT 0 COMMENT ''Fail quantity'' AFTER pass_qty',
    'SELECT ''mes_quality_check.fail_qty already exists'' AS info'
  )
  FROM information_schema.columns
  WHERE table_schema = DATABASE() AND table_name = 'mes_quality_check' AND column_name = 'fail_qty'
);
PREPARE stmt FROM @add_fail_qty_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_check_type_sql := (
  SELECT IF(
    COUNT(*) = 0,
    'ALTER TABLE mes_quality_check ADD COLUMN check_type TINYINT NOT NULL DEFAULT 0 COMMENT ''Check type: 0 initial, 1 recheck'' AFTER defect_desc',
    'SELECT ''mes_quality_check.check_type already exists'' AS info'
  )
  FROM information_schema.columns
  WHERE table_schema = DATABASE() AND table_name = 'mes_quality_check' AND column_name = 'check_type'
);
PREPARE stmt FROM @add_check_type_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_original_check_sql := (
  SELECT IF(
    COUNT(*) = 0,
    'ALTER TABLE mes_quality_check ADD COLUMN original_check_id BIGINT NULL COMMENT ''Original failed quality check id'' AFTER check_type',
    'SELECT ''mes_quality_check.original_check_id already exists'' AS info'
  )
  FROM information_schema.columns
  WHERE table_schema = DATABASE() AND table_name = 'mes_quality_check' AND column_name = 'original_check_id'
);
PREPARE stmt FROM @add_original_check_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_rework_task_sql := (
  SELECT IF(
    COUNT(*) = 0,
    'ALTER TABLE mes_quality_check ADD COLUMN rework_task_id BIGINT NULL COMMENT ''Related rework task id'' AFTER original_check_id',
    'SELECT ''mes_quality_check.rework_task_id already exists'' AS info'
  )
  FROM information_schema.columns
  WHERE table_schema = DATABASE() AND table_name = 'mes_quality_check' AND column_name = 'rework_task_id'
);
PREPARE stmt FROM @add_rework_task_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Fill defaults for old rows so list/statistics SQL can work safely.
UPDATE mes_quality_check
SET check_qty = COALESCE(NULLIF(check_qty, 0), 1),
    pass_qty = CASE WHEN pass_qty IS NULL OR pass_qty < 0 THEN CASE WHEN result = 1 THEN COALESCE(NULLIF(check_qty, 0), 1) ELSE 0 END ELSE pass_qty END,
    fail_qty = CASE WHEN fail_qty IS NULL OR fail_qty < 0 THEN CASE WHEN result = 0 THEN COALESCE(NULLIF(check_qty, 0), 1) ELSE 0 END ELSE fail_qty END,
    check_type = COALESCE(check_type, 0);

-- Allow the same product_sn to have both initial check and recheck records.
-- Drop old unique index uk_quality_sn and use a normal index instead.
SET @drop_quality_sn_unique_sql := (
  SELECT IF(
    COUNT(*) > 0,
    'ALTER TABLE mes_quality_check DROP INDEX uk_quality_sn',
    'SELECT ''uk_quality_sn not exists'' AS info'
  )
  FROM information_schema.statistics
  WHERE table_schema = DATABASE() AND table_name = 'mes_quality_check' AND index_name = 'uk_quality_sn' AND non_unique = 0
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
  WHERE table_schema = DATABASE() AND table_name = 'mes_quality_check' AND index_name = 'idx_quality_sn'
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
  WHERE table_schema = DATABASE() AND table_name = 'mes_quality_check' AND index_name = 'uk_quality_rework_task'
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
  WHERE table_schema = DATABASE() AND table_name = 'mes_quality_check' AND index_name = 'idx_quality_original_check'
);
PREPARE stmt FROM @add_original_idx_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
