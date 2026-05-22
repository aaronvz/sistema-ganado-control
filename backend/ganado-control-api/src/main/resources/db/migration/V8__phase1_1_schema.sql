-- ============================================================
-- Phase 1.1 — Schema additions
-- ============================================================

-- Unidad comercial por res (modelo funcional Fase 1.1)
CREATE TABLE IF NOT EXISTS cattle_commercial_unit (
    id               bigserial          PRIMARY KEY,
    cattle_id        bigint             NOT NULL REFERENCES cattle(id) ON DELETE CASCADE,
    unit_code        varchar(10)        NOT NULL,
    weight_lbs       numeric(12,2)      NOT NULL,
    customer_name    varchar(160),
    notes            varchar(500),
    created_at       timestamp          NOT NULL DEFAULT now(),
    updated_at       timestamp          NOT NULL DEFAULT now(),
    CONSTRAINT uq_cattle_unit_code UNIQUE (cattle_id, unit_code)
);

CREATE INDEX IF NOT EXISTS idx_commercial_unit_cattle ON cattle_commercial_unit(cattle_id);

CREATE TRIGGER trg_cattle_commercial_unit_updated
BEFORE UPDATE ON cattle_commercial_unit
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Precio de menudo por res en truck_trip
ALTER TABLE truck_trip
    ADD COLUMN IF NOT EXISTS menudo_price_per_cattle numeric(12,2) NOT NULL DEFAULT 0;
