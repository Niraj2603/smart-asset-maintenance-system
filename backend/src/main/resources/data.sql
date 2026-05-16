INSERT INTO users (username, password, role)
VALUES
    ('admin', '$2b$10$95MksVRLW3hMCoHU8ymhbeUqOti1sIYpm9YuBmbw9fypDMzUiK0pW', 'ADMIN'),
    ('operator', '$2b$10$f4j9/Kbw0HYVb6umuvVJ1.OOYQhseg/F6uLsq3yM66aQ.Os7Zkxdq', 'OPERATOR')
ON DUPLICATE KEY UPDATE
    password = VALUES(password),
    role = VALUES(role);

INSERT INTO machines (
    id,
    name,
    manufacturer_name,
    model_number,
    purchase_date,
    warranty_expiry_date,
    health_status,
    is_under_maintenance
)
VALUES
    ('M001', 'Air Compressor', 'Atlas Copco', 'GA-15', '2021-03-10', '2026-03-10', 'NORMAL', FALSE),
    ('M002', 'Conveyor Belt Motor', 'Siemens', 'SM-CV200', '2020-07-15', '2025-07-15', 'NORMAL', FALSE),
    ('M003', 'Cooling Tower', 'Baltimore Aircoil', 'BAC-CT50', '2022-01-20', '2027-01-20', 'NORMAL', FALSE),
    ('M004', 'Hydraulic Pump', 'Bosch Rexroth', 'HY-P400', '2021-11-05', '2026-11-05', 'NORMAL', FALSE),
    ('M005', 'Generator', 'Cummins', 'C150D5', '2019-06-01', '2024-06-01', 'NORMAL', FALSE)
ON DUPLICATE KEY UPDATE
    name = VALUES(name),
    manufacturer_name = VALUES(manufacturer_name),
    model_number = VALUES(model_number),
    purchase_date = VALUES(purchase_date),
    warranty_expiry_date = VALUES(warranty_expiry_date);
