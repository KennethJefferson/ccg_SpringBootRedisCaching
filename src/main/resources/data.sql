-- =============================================================================
-- Initial Data for Redis Caching Demo
-- This script runs automatically on application startup with H2 database
-- =============================================================================

-- Insert sample employees
INSERT INTO employee (employee_name, employee_email, address) VALUES
('John Doe', 'john.doe@example.com', '123 Main Street, New York, NY'),
('Jane Smith', 'jane.smith@example.com', '456 Oak Avenue, Los Angeles, CA'),
('Bob Johnson', 'bob.johnson@example.com', '789 Pine Road, Chicago, IL'),
('Alice Williams', 'alice.williams@example.com', '321 Elm Street, Houston, TX'),
('Charlie Brown', 'charlie.brown@example.com', '654 Maple Drive, Phoenix, AZ');
