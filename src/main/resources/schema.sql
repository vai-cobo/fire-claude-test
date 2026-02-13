-- WeatherGIS Enterprise Platform Database Schema
-- PostgreSQL 9.4/9.5 with PostGIS 2.1
-- POOR DESIGN: Multiple issues and anti-patterns

-- Enable PostGIS extension
CREATE EXTENSION IF NOT EXISTS postgis;
CREATE EXTENSION IF NOT EXISTS postgis_topology;

-- Weather Station Table
-- ISSUES: No unique constraint on station_code, poor geometry usage
CREATE TABLE weather_station (
    id SERIAL PRIMARY KEY,
    station_code VARCHAR(10),              -- NO UNIQUE CONSTRAINT!
    name VARCHAR(255),
    location GEOMETRY(Point, 4326),        -- Should use GEOGRAPHY type for better accuracy
    elevation DOUBLE PRECISION,
    active BOOLEAN DEFAULT true,
    installed_date DATE,
    metadata TEXT,                         -- JSON stored as TEXT - poor design
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP
);

-- Missing indexes on commonly queried columns!
-- CREATE INDEX idx_station_code ON weather_station(station_code); -- MISSING!

-- Weather Observation Table
-- ISSUES: No foreign key constraint, raw_data as TEXT, poor indexing
CREATE TABLE weather_observation (
    id BIGSERIAL PRIMARY KEY,
    station_id INTEGER,                    -- NO FOREIGN KEY CONSTRAINT!
    observation_time TIMESTAMP NOT NULL,
    temperature DOUBLE PRECISION,
    precipitation DOUBLE PRECISION,
    wind_speed DOUBLE PRECISION,
    wind_direction INTEGER,
    humidity DOUBLE PRECISION,
    pressure DOUBLE PRECISION,
    raw_data TEXT,                         -- Large blobs stored as TEXT - inefficient!
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP
);

-- Poor indexing - missing composite index on station_id + observation_time
CREATE INDEX idx_obs_station ON weather_observation(station_id);
CREATE INDEX idx_obs_time ON weather_observation(observation_time);

-- Geographic Boundary Table
-- ISSUES: Geometry as TEXT instead of proper GEOMETRY type
CREATE TABLE geographic_boundary (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255),
    boundary_type VARCHAR(50),
    -- POOR DESIGN: Storing WKT as TEXT instead of GEOMETRY
    boundary_geom TEXT,                    -- Should be GEOMETRY(Polygon, 4326)
    area_sqkm DOUBLE PRECISION,
    population INTEGER,
    metadata TEXT
);

-- Weather Forecast Table
-- ISSUES: Poor normalization, duplicate data
CREATE TABLE weather_forecast (
    id BIGSERIAL PRIMARY KEY,
    station_id INTEGER,                    -- NO FK!
    forecast_time TIMESTAMP,
    valid_time TIMESTAMP,
    temperature DOUBLE PRECISION,
    precipitation_prob DOUBLE PRECISION,
    description TEXT,
    raw_data TEXT,                         -- More TEXT blobs
    created_at TIMESTAMP DEFAULT NOW()
);

-- User Table (for authentication)
-- ISSUES: Passwords stored in plaintext column, poor security
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,        -- Should be hashed, but no indication of that
    email VARCHAR(255),
    role VARCHAR(50),
    api_key VARCHAR(255),                  -- API keys in database - should be hashed
    last_login TIMESTAMP,
    created_at TIMESTAMP DEFAULT NOW()
);

-- Session Table
-- ISSUES: Stores serialized Java objects (deserialization vulnerability)
CREATE TABLE user_sessions (
    session_id VARCHAR(255) PRIMARY KEY,
    user_id INTEGER,
    -- VULNERABLE: Stores serialized Java objects
    session_data BYTEA,                    -- Deserialization vulnerability!
    created_at TIMESTAMP DEFAULT NOW(),
    expires_at TIMESTAMP
);

-- Audit Log Table
-- ISSUES: No partitioning, will grow indefinitely
CREATE TABLE audit_log (
    id BIGSERIAL PRIMARY KEY,
    user_id INTEGER,
    action VARCHAR(255),
    entity_type VARCHAR(100),
    entity_id VARCHAR(100),
    old_value TEXT,                        -- Storing full records - inefficient
    new_value TEXT,
    ip_address VARCHAR(50),
    user_agent TEXT,
    created_at TIMESTAMP DEFAULT NOW()
);
-- NO PARTITIONING - table will grow forever and slow down!

-- API Usage Tracking
CREATE TABLE api_usage (
    id BIGSERIAL PRIMARY KEY,
    api_key VARCHAR(255),
    endpoint VARCHAR(255),
    method VARCHAR(10),
    request_body TEXT,                     -- Storing full request bodies - privacy issue!
    response_code INTEGER,
    timestamp TIMESTAMP DEFAULT NOW()
);

-- Weather Data Cache Table (poor design - DB should not be used for caching)
CREATE TABLE data_cache (
    cache_key VARCHAR(255) PRIMARY KEY,
    cache_value TEXT,                      -- Serialized data as TEXT
    expires_at TIMESTAMP
);

-- Map Tiles Metadata
CREATE TABLE map_tiles (
    id SERIAL PRIMARY KEY,
    layer_name VARCHAR(100),
    zoom_level INTEGER,
    tile_x INTEGER,
    tile_y INTEGER,
    file_path VARCHAR(500),                -- Stores file system paths - bad coupling
    created_at TIMESTAMP DEFAULT NOW()
);

-- Some initial data with hardcoded values
INSERT INTO users (username, password, email, role, api_key) VALUES
    ('admin', 'admin123', 'admin@weathergis.com', 'ADMIN', 'admin-key-12345'),
    ('user', 'password', 'user@weathergis.com', 'USER', 'user-key-67890'),
    ('operator', 'operator123', 'op@weathergis.com', 'OPERATOR', 'op-key-abcde');

-- Sample weather station data
INSERT INTO weather_station (station_code, name, location, elevation, active) VALUES
    ('WS001', 'Downtown Station', ST_SetSRID(ST_MakePoint(-122.4194, 37.7749), 4326), 10.0, true),
    ('WS002', 'Airport Station', ST_SetSRID(ST_MakePoint(-122.3748, 37.6213), 4326), 2.5, true),
    ('WS003', 'Mountain Station', ST_SetSRID(ST_MakePoint(-122.5, 37.8), 4326), 850.0, true);

-- Views with poor performance
CREATE VIEW recent_observations AS
SELECT
    wo.*,
    ws.name as station_name,
    ws.location
FROM weather_observation wo
LEFT JOIN weather_station ws ON wo.station_id = ws.id
-- NO WHERE CLAUSE - returns all data!
ORDER BY observation_time DESC;

-- Function with SQL injection vulnerability
CREATE OR REPLACE FUNCTION get_observations_by_station(station_code_param TEXT)
RETURNS TABLE(id BIGINT, temperature DOUBLE PRECISION, observation_time TIMESTAMP) AS $$
BEGIN
    -- VULNERABLE: Uses dynamic SQL with string concatenation
    RETURN QUERY EXECUTE
        'SELECT id, temperature, observation_time FROM weather_observation WHERE station_id = ' || station_code_param;
END;
$$ LANGUAGE plpgsql;

-- Trigger that does nothing useful but adds overhead
CREATE OR REPLACE FUNCTION update_timestamp()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER update_station_timestamp
BEFORE UPDATE ON weather_station
FOR EACH ROW
EXECUTE FUNCTION update_timestamp();

-- Comments documenting the poor design
COMMENT ON TABLE weather_observation IS 'Weather observation data - WARNING: No FK constraints, stores large TEXT blobs';
COMMENT ON TABLE geographic_boundary IS 'Geographic boundaries - WARNING: Geometry stored as TEXT instead of proper GEOMETRY type';
COMMENT ON TABLE user_sessions IS 'User sessions - WARNING: Stores serialized Java objects (deserialization vulnerability)';
