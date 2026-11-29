/* CREATING THE DATABASE */
CREATE DATABASE bus_fleet_management_001 CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

/* CREATING THE USER FOR THE APP */
CREATE USER 'bus_fleet_management_001'@'localhost' IDENTIFIED BY '4vQ56#&hA5tS';

/* SETTING PERMISSIONS FOR THE USER */
GRANT ALL PRIVILEGES ON bus_fleet_management_001.* TO 'bus_fleet_management_001'@'localhost';
FLUSH PRIVILEGES;

USE bus_fleet_management_001;

DROP TABLE system_settings;
CREATE TABLE system_settings (
    setting_key VARCHAR(100) NOT NULL UNIQUE PRIMARY KEY,
    setting_value VARCHAR(255) NOT NULL,

    description VARCHAR(500),

    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP
);

INSERT INTO system_settings(setting_key, setting_value, description) VALUES
('COST_PER_KM_PLAIN', '', 'Cost per KM (Plain Roads)'),
('COST_PER_KM_HILL', '', 'Cost per KM (Hillside Roads)'),
('MINIMUM_BOOKING_DISTANCE', '', 'Minimum Distance Allowed (KM)'),
('MAXIMUM_BOOKING_DISTANCE', '', 'Maximum Distance Allowed (KM)'),
('AUTO_DIESEL_PRICE', '', 'Current Auto Diesel Price');



SELECT * FROM system_settings;