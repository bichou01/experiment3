-- Existing database only. Safe to repeat; never drops data.
SET @exists = (SELECT COUNT(*) FROM information_schema.columns
 WHERE table_schema = DATABASE() AND table_name = 'products' AND column_name = 'image_url');
SET @migration = IF(@exists = 0, 'ALTER TABLE products ADD COLUMN image_url VARCHAR(2048) NULL', 'SELECT 1');
PREPARE migration FROM @migration;
EXECUTE migration;
DEALLOCATE PREPARE migration;
