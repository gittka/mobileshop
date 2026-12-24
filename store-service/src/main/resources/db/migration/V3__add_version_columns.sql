-- Version 3: Add optimistic locking version columns required by @Version on
-- Store and StoreStaff entities.
ALTER TABLE stores ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE store_staff ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;
