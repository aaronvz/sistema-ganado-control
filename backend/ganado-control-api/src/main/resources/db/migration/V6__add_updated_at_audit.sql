-- ============================
-- Agregar columna updated_at
-- ============================

ALTER TABLE truck_trip ADD COLUMN updated_at timestamp;
ALTER TABLE cattle ADD COLUMN updated_at timestamp;
ALTER TABLE cattle_processing ADD COLUMN updated_at timestamp;
ALTER TABLE cattle_butchering ADD COLUMN updated_at timestamp;
ALTER TABLE cattle_byproduct ADD COLUMN updated_at timestamp;

-- ============================
-- Inicializar datos existentes
-- ============================

UPDATE truck_trip SET updated_at = created_at;
UPDATE cattle SET updated_at = created_at;
UPDATE cattle_processing SET updated_at = created_at;
UPDATE cattle_butchering SET updated_at = created_at;
UPDATE cattle_byproduct SET updated_at = created_at;

-- ============================
-- Hacer NOT NULL + DEFAULT
-- ============================

ALTER TABLE truck_trip ALTER COLUMN updated_at SET NOT NULL;
ALTER TABLE cattle ALTER COLUMN updated_at SET NOT NULL;
ALTER TABLE cattle_processing ALTER COLUMN updated_at SET NOT NULL;
ALTER TABLE cattle_butchering ALTER COLUMN updated_at SET NOT NULL;
ALTER TABLE cattle_byproduct ALTER COLUMN updated_at SET NOT NULL;

ALTER TABLE truck_trip ALTER COLUMN updated_at SET DEFAULT now();
ALTER TABLE cattle ALTER COLUMN updated_at SET DEFAULT now();
ALTER TABLE cattle_processing ALTER COLUMN updated_at SET DEFAULT now();
ALTER TABLE cattle_butchering ALTER COLUMN updated_at SET DEFAULT now();
ALTER TABLE cattle_byproduct ALTER COLUMN updated_at SET DEFAULT now();

-- ============================
-- Trigger para auto-update
-- ============================

CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
  NEW.updated_at = now();
  RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER trg_truck_trip_updated
BEFORE UPDATE ON truck_trip
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER trg_cattle_updated
BEFORE UPDATE ON cattle
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER trg_cattle_processing_updated
BEFORE UPDATE ON cattle_processing
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER trg_cattle_butchering_updated
BEFORE UPDATE ON cattle_butchering
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER trg_cattle_byproduct_updated
BEFORE UPDATE ON cattle_byproduct
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();