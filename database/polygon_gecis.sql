-- Mevcut V2 veritabanını yedekledikten sonra çalıştırın.
USE pusula_v2_db;
SET @sql = IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='arama_bolgeleri' AND column_name='polygon'), 'SELECT 1', 'ALTER TABLE arama_bolgeleri ADD COLUMN polygon TEXT NULL');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
