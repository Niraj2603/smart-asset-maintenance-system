CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'OPERATOR') NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS machines (
    id VARCHAR(10) PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    manufacturer_name VARCHAR(150),
    model_number VARCHAR(100),
    purchase_date DATE,
    warranty_expiry_date DATE,
    health_status ENUM('NORMAL', 'WARNING', 'CRITICAL') DEFAULT 'NORMAL',
    is_under_maintenance BOOLEAN DEFAULT FALSE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS sensor_readings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    machine_id VARCHAR(10) NOT NULL,
    parameter_name VARCHAR(100) NOT NULL,
    parameter_value DECIMAL(10, 2) NOT NULL,
    unit VARCHAR(20) NOT NULL,
    recorded_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_sensor_readings_machine_recorded (machine_id, recorded_at),
    CONSTRAINT fk_sensor_readings_machine
        FOREIGN KEY (machine_id) REFERENCES machines(id)
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS maintenance_tickets (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    machine_id VARCHAR(10) NOT NULL,
    technician_name VARCHAR(150) NOT NULL,
    technician_id VARCHAR(50) NOT NULL,
    technician_mobile VARCHAR(15) NOT NULL,
    status ENUM('OPEN', 'IN_PROGRESS', 'CLOSED') DEFAULT 'OPEN',
    opened_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    closed_at DATETIME NULL,
    notes TEXT NULL,
    INDEX idx_tickets_machine_status (machine_id, status),
    CONSTRAINT fk_maintenance_tickets_machine
        FOREIGN KEY (machine_id) REFERENCES machines(id)
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS warning_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    machine_id VARCHAR(10) NOT NULL,
    health_status ENUM('WARNING', 'CRITICAL') NOT NULL,
    logged_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_warning_log_machine_status_logged (machine_id, health_status, logged_at),
    CONSTRAINT fk_warning_log_machine
        FOREIGN KEY (machine_id) REFERENCES machines(id)
        ON DELETE CASCADE
);
