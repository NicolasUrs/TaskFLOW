-- Adjust database name if different
USE taskflow;

-- Create DB users
CREATE USER IF NOT EXISTS 'taskflow_admin'@'localhost' IDENTIFIED BY 'Admin_Strong_123!';
CREATE USER IF NOT EXISTS 'taskflow_app'@'localhost' IDENTIFIED BY 'App_Strong_123!';

-- Admin: full control on schema
GRANT ALL PRIVILEGES ON taskflow.* TO 'taskflow_admin'@'localhost';

-- App user: least privileges (CRUD on relevant tables)
GRANT SELECT, INSERT, UPDATE, DELETE ON taskflow.users TO 'taskflow_app'@'localhost';
GRANT SELECT, INSERT, UPDATE, DELETE ON taskflow.appointments TO 'taskflow_app'@'localhost';
GRANT SELECT ON taskflow.service_types TO 'taskflow_app'@'localhost';

FLUSH PRIVILEGES;
