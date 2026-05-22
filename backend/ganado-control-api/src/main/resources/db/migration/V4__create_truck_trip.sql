CREATE INDEX IF NOT EXISTS idx_truck_trip_status ON truck_trip(status);
CREATE INDEX IF NOT EXISTS idx_truck_trip_trip_date ON truck_trip(trip_date);