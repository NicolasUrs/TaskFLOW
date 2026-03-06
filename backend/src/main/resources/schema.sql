CREATE TABLE IF NOT EXISTS users (
                                     id INT AUTO_INCREMENT PRIMARY KEY,
                                     name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',

    google_connected BOOLEAN NOT NULL DEFAULT FALSE,
    google_refresh_token TEXT NULL,
    google_access_token TEXT NULL,
    google_token_expiry DATETIME NULL,
    google_calendar_id VARCHAR(100) NULL
    );

CREATE TABLE IF NOT EXISTS service_types (
                                             id INT AUTO_INCREMENT PRIMARY KEY,
                                             name VARCHAR(120) NOT NULL,
    duration_minutes INT NOT NULL DEFAULT 0
    );

CREATE TABLE IF NOT EXISTS appointments (
                                            id CHAR(36) PRIMARY KEY,
    user_id INT NOT NULL,
    service_type_id INT NULL,
    service_name VARCHAR(200) NOT NULL,
    date_time DATETIME NOT NULL,
    created_by VARCHAR(150) NOT NULL,

    google_event_id VARCHAR(200) NULL,

    reminder_12h_sent BOOLEAN NOT NULL DEFAULT FALSE,
    reminder_now_sent BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT fk_appointments_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_appointments_service_type FOREIGN KEY (service_type_id) REFERENCES service_types(id) ON DELETE SET NULL
    );
