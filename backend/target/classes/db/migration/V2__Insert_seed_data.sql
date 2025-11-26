-- Insert default departments
INSERT INTO departments (id, name, code, color, description) VALUES
    (uuid_generate_v4(), 'Rice', 'RICE', '#10b981', 'Rice products and distribution'),
    (uuid_generate_v4(), 'Chemical', 'CHEM', '#3b82f6', 'Chemical products and pesticides'),
    (uuid_generate_v4(), 'Food', 'FOOD', '#f59e0b', 'Food products and processing'),
    (uuid_generate_v4(), 'Feed', 'FEED', '#8b5cf6', 'Animal feed and nutrition'),
    (uuid_generate_v4(), 'Fertilizer', 'FERT', '#ef4444', 'Fertilizers and soil products');

-- Insert admin user (password: admin123)
-- Password is BCrypt hashed
INSERT INTO users (id, username, email, password, full_name, role, is_active) VALUES
    (uuid_generate_v4(), 'admin', 'admin@company.com', '$2a$10$xJ5VZ5dNFT3qFhKyQQJJg.X0P9K.0jNjv3jY7rYQ6zVZL4x9P5fZy', 'System Administrator', 'ADMIN', true);

-- Insert sample customers for Rice department
INSERT INTO customers (id, department_id, name, contact_person, phone, email, products_used, status, revenue, notes, created_by)
SELECT 
    uuid_generate_v4(),
    d.id,
    'Tư Hùng Rice Mill',
    'Anh Hùng',
    '0901234567',
    'tuhung@example.com',
    'Gạo ST25, Gạo Jasmine',
    'ACTIVE',
    '500M',
    'Long-term customer, high quality requirements',
    'admin'
FROM departments d WHERE d.code = 'RICE';

INSERT INTO customers (id, department_id, name, contact_person, phone, email, products_used, status, revenue, notes, created_by)
SELECT 
    uuid_generate_v4(),
    d.id,
    'Minh Phát Trading',
    'Chị Minh',
    '0902345678',
    'minhphat@example.com',
    'Rice export quality',
    'ACTIVE',
    '800M',
    'Export focused, needs quality certificates',
    'admin'
FROM departments d WHERE d.code = 'RICE';

-- Insert sample customers for Chemical department
INSERT INTO customers (id, department_id, name, contact_person, phone, email, products_used, status, revenue, notes, created_by)
SELECT 
    uuid_generate_v4(),
    d.id,
    'ABC Agro Company',
    'Chị Lan',
    '0903456789',
    'abc@example.com',
    'Thuốc trừ sâu, Thuốc diệt cỏ',
    'ACTIVE',
    '1.2B',
    'Large scale farming operations',
    'admin'
FROM departments d WHERE d.code = 'CHEM';

-- Insert sample customers for Food department
INSERT INTO customers (id, department_id, name, contact_person, phone, email, products_used, status, revenue, notes, created_by)
SELECT 
    uuid_generate_v4(),
    d.id,
    'Golden Food Processing',
    'Anh Tuấn',
    '0904567890',
    'golden@example.com',
    'Food additives, Preservatives',
    'ACTIVE',
    '600M',
    'Food processing company',
    'admin'
FROM departments d WHERE d.code = 'FOOD';

-- Insert cross-sell opportunities (potential needs)
-- Rice customer might need Chemical products
INSERT INTO potential_needs (id, customer_id, target_department_id, priority, notes, status)
SELECT 
    uuid_generate_v4(),
    c.id,
    d.id,
    'HIGH',
    'Customer has rice farms, could use pesticides',
    'IDENTIFIED'
FROM customers c
CROSS JOIN departments d
WHERE c.name = 'Tư Hùng Rice Mill' 
  AND d.code = 'CHEM';

-- Rice customer might need Fertilizer
INSERT INTO potential_needs (id, customer_id, target_department_id, priority, notes, status)
SELECT 
    uuid_generate_v4(),
    c.id,
    d.id,
    'MEDIUM',
    'Rice farming requires fertilizers',
    'IDENTIFIED'
FROM customers c
CROSS JOIN departments d
WHERE c.name = 'Tư Hùng Rice Mill' 
  AND d.code = 'FERT';

-- Chemical customer might need Feed products
INSERT INTO potential_needs (id, customer_id, target_department_id, priority, notes, status)
SELECT 
    uuid_generate_v4(),
    c.id,
    d.id,
    'MEDIUM',
    'Agro company also has livestock operations',
    'IDENTIFIED'
FROM customers c
CROSS JOIN departments d
WHERE c.name = 'ABC Agro Company' 
  AND d.code = 'FEED';

-- Chemical customer might need Rice products
INSERT INTO potential_needs (id, customer_id, target_department_id, priority, notes, status)
SELECT 
    uuid_generate_v4(),
    c.id,
    d.id,
    'LOW',
    'Company might be interested in rice trading',
    'IDENTIFIED'
FROM customers c
CROSS JOIN departments d
WHERE c.name = 'ABC Agro Company' 
  AND d.code = 'RICE';
