CREATE TABLE IF NOT EXISTS devices (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    device_id VARCHAR(64) NOT NULL,
    device_name VARCHAR(128) NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'offline',
    latest_temperature DOUBLE NULL,
    latest_humidity DOUBLE NULL,
    latest_updated_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_devices_device_id UNIQUE (device_id)
);
