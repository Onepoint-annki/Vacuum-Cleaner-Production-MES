-- Add idempotent unique indexes for product SN master business tables.
-- Target database: vacuum_mes
--
-- Scope:
--   mes_product_storage.product_sn: one finished product SN can have only one current storage record.
--   mes_storage_out.product_sn: one finished product SN can have only one outbound record.
--
-- Notes:
--   The following product_sn fields are intentionally not made single-column unique here because they are
--   business event/history tables and may legally contain repeated SN values in current MES flows:
--   mes_produce_record.product_sn       - rework production may reuse the same product SN.
--   mes_quality_check.product_sn        - initial check and recheck may reuse the same product SN.
--   mes_inventory_movement.product_sn   - one product SN may have inbound/outbound movement rows.
--   mes_production_exception.product_sn - one product SN may have multiple exception reports.
--   mes_rework_task.product_sn          - one product SN may have rework history.
--
-- The script checks column existence, duplicate SN data and existing unique indexes before altering tables.
-- If duplicate non-empty SN values already exist in a table, it prints a warning and skips that table
-- instead of failing. Please clean duplicate data first, then rerun this script.
USE vacuum_mes;

-- mes_product_storage.product_sn: current schema usually already has uk_storage_sn.
SET @storage_sn_column_exists := (
  SELECT COUNT(*)
  FROM information_schema.columns
  WHERE table_schema = DATABASE()
    AND table_name = 'mes_product_storage'
    AND column_name = 'product_sn'
);

SET @storage_sn_unique_exists := (
  SELECT COUNT(DISTINCT s.index_name)
  FROM information_schema.statistics s
  WHERE s.table_schema = DATABASE()
    AND s.table_name = 'mes_product_storage'
    AND s.non_unique = 0
    AND s.index_name IN (
      SELECT index_name
      FROM information_schema.statistics
      WHERE table_schema = DATABASE()
        AND table_name = 'mes_product_storage'
      GROUP BY index_name
      HAVING COUNT(*) = 1 AND SUM(column_name = 'product_sn') = 1
    )
);

SET @storage_sn_target_index_exists := (
  SELECT COUNT(*)
  FROM information_schema.statistics
  WHERE table_schema = DATABASE()
    AND table_name = 'mes_product_storage'
    AND index_name = 'uk_storage_sn'
);

SET @storage_sn_duplicate_count := 0;
SET @count_storage_sn_duplicate_sql := IF(
  @storage_sn_column_exists = 0,
  'SELECT 0 INTO @storage_sn_duplicate_count',
  'SELECT COUNT(*) INTO @storage_sn_duplicate_count FROM (SELECT product_sn FROM mes_product_storage WHERE product_sn IS NOT NULL AND product_sn <> '''' GROUP BY product_sn HAVING COUNT(*) > 1) t'
);
PREPARE stmt FROM @count_storage_sn_duplicate_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_storage_sn_unique_sql := IF(
  @storage_sn_column_exists = 0,
  'SELECT ''mes_product_storage.product_sn not exists, skipped'' AS info',
  IF(
    @storage_sn_unique_exists > 0,
    'SELECT ''mes_product_storage.product_sn unique index already exists'' AS info',
    IF(
      @storage_sn_duplicate_count > 0,
      'SELECT ''mes_product_storage.product_sn has duplicate values, please clean data before adding unique index'' AS info',
      IF(
        @storage_sn_target_index_exists > 0,
        'ALTER TABLE mes_product_storage ADD UNIQUE KEY uk_product_storage_product_sn (product_sn)',
        'ALTER TABLE mes_product_storage ADD UNIQUE KEY uk_storage_sn (product_sn)'
      )
    )
  )
);
PREPARE stmt FROM @add_storage_sn_unique_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- mes_storage_out.product_sn: current extension schema usually already has uk_storage_out_sn.
SET @storage_out_sn_column_exists := (
  SELECT COUNT(*)
  FROM information_schema.columns
  WHERE table_schema = DATABASE()
    AND table_name = 'mes_storage_out'
    AND column_name = 'product_sn'
);

SET @storage_out_sn_unique_exists := (
  SELECT COUNT(DISTINCT s.index_name)
  FROM information_schema.statistics s
  WHERE s.table_schema = DATABASE()
    AND s.table_name = 'mes_storage_out'
    AND s.non_unique = 0
    AND s.index_name IN (
      SELECT index_name
      FROM information_schema.statistics
      WHERE table_schema = DATABASE()
        AND table_name = 'mes_storage_out'
      GROUP BY index_name
      HAVING COUNT(*) = 1 AND SUM(column_name = 'product_sn') = 1
    )
);

SET @storage_out_sn_target_index_exists := (
  SELECT COUNT(*)
  FROM information_schema.statistics
  WHERE table_schema = DATABASE()
    AND table_name = 'mes_storage_out'
    AND index_name = 'uk_storage_out_sn'
);

SET @storage_out_sn_duplicate_count := 0;
SET @count_storage_out_sn_duplicate_sql := IF(
  @storage_out_sn_column_exists = 0,
  'SELECT 0 INTO @storage_out_sn_duplicate_count',
  'SELECT COUNT(*) INTO @storage_out_sn_duplicate_count FROM (SELECT product_sn FROM mes_storage_out WHERE product_sn IS NOT NULL AND product_sn <> '''' GROUP BY product_sn HAVING COUNT(*) > 1) t'
);
PREPARE stmt FROM @count_storage_out_sn_duplicate_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_storage_out_sn_unique_sql := IF(
  @storage_out_sn_column_exists = 0,
  'SELECT ''mes_storage_out.product_sn not exists, skipped'' AS info',
  IF(
    @storage_out_sn_unique_exists > 0,
    'SELECT ''mes_storage_out.product_sn unique index already exists'' AS info',
    IF(
      @storage_out_sn_duplicate_count > 0,
      'SELECT ''mes_storage_out.product_sn has duplicate values, please clean data before adding unique index'' AS info',
      IF(
        @storage_out_sn_target_index_exists > 0,
        'ALTER TABLE mes_storage_out ADD UNIQUE KEY uk_storage_out_product_sn (product_sn)',
        'ALTER TABLE mes_storage_out ADD UNIQUE KEY uk_storage_out_sn (product_sn)'
      )
    )
  )
);
PREPARE stmt FROM @add_storage_out_sn_unique_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

